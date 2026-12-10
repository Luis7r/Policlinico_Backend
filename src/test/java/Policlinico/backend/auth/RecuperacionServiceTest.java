package Policlinico.backend.auth;
import Policlinico.backend.usuario.*;
import Policlinico.backend.notificacion.NotificacionService;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
class RecuperacionServiceTest {
 UsuarioRepository users; RecuperacionRepository repo; NotificacionService mail; RecuperacionService service;
 AtomicReference<Recuperacion> stored; Clock clock; Usuario user; String code; Instant now=Instant.parse("2026-11-08T12:00:00Z");
 BCryptPasswordEncoder encoder=new BCryptPasswordEncoder(4);
 @BeforeEach void setup(){
  users=mock(UsuarioRepository.class);repo=mock(RecuperacionRepository.class);mail=mock(NotificacionService.class);clock=mock(Clock.class);
  when(clock.instant()).thenReturn(now); stored=new AtomicReference<>();
  user=new Usuario();user.setIdUser(1);user.setCorreo("correo-de-la-cuenta");
  when(users.bloquearCorreo(anyString())).thenReturn(Optional.of(user));
  when(repo.findById(1)).thenAnswer(i->Optional.ofNullable(stored.get()));
  when(repo.save(any())).thenAnswer(i->{stored.set(i.getArgument(0));return i.getArgument(0);});
  doAnswer(i->{stored.set(null);return null;}).when(repo).delete(any());
  when(mail.enviar(anyString(),anyString(),anyString())).thenAnswer(i->{var m=java.util.regex.Pattern.compile("[0-9]{6}").matcher((String)i.getArgument(2));assertTrue(m.find());code=m.group();return true;});
  service=new RecuperacionService(users,repo,encoder,mail,clock);
 }
 void solicitar(){service.solicitar(user.getCorreo());}
 @Test void envioHashYCambioUnaSolaVez(){
  solicitar();assertNotEquals(code,stored.get().codigoHash);
  var permiso=service.verificar(user.getCorreo(),code).get("permiso");
  assertNotEquals(permiso,stored.get().permisoHash);
  service.cambiar(user.getCorreo(),permiso,"ClaveNueva123");
  assertTrue(encoder.matches("ClaveNueva123",user.getClaveHash()));
  assertThrows(ResponseStatusException.class,()->service.cambiar(user.getCorreo(),permiso,"OtraClave123"));
 }
 @Test void incorrectoBloqueadoTrasCincoIntentos(){
  solicitar();String incorrecto=code.equals("000000")?"111111":"000000";
  for(int i=0;i<5;i++)assertThrows(ResponseStatusException.class,()->service.verificar(user.getCorreo(),incorrecto));
  assertEquals(5,stored.get().intentos);
  assertThrows(ResponseStatusException.class,()->service.verificar(user.getCorreo(),code));
 }
 @Test void venceExactamenteEnCincoMinutos(){
  solicitar();when(clock.instant()).thenReturn(now.plusSeconds(300));
  assertThrows(ResponseStatusException.class,()->service.verificar(user.getCorreo(),code));
 }
 @Test void permisoNoPermiteCambioTrasVencimiento(){
  solicitar();String permiso=service.verificar(user.getCorreo(),code).get("permiso");
  when(clock.instant()).thenReturn(now.plusSeconds(300));
  assertThrows(ResponseStatusException.class,()->service.cambiar(user.getCorreo(),permiso,"ClaveNueva123"));
  verify(users,never()).save(any());
 }
 @Test void reenvioInvalidaPermisoAnteriorYLimitaFrecuencia(){
  solicitar();String permiso=service.verificar(user.getCorreo(),code).get("permiso");
  assertEquals(429,assertThrows(ResponseStatusException.class,()->solicitar()).getStatusCode().value());
  when(clock.instant()).thenReturn(now.plusSeconds(61));solicitar();
  assertNull(stored.get().permisoHash);
  assertThrows(ResponseStatusException.class,()->service.cambiar(user.getCorreo(),permiso,"ClaveNueva123"));
 }
 @Test void correoDesconocidoNoRevelaCuenta(){
  when(users.bloquearCorreo(anyString())).thenReturn(Optional.empty());
  assertTrue(service.solicitar("no-registrado").containsKey("vence"));
  verify(mail,never()).enviar(anyString(),anyString(),anyString());
 }
 @Test void falloSmtpNoGuardaCodigo(){
  doReturn(false).when(mail).enviar(anyString(),anyString(),anyString());
  assertEquals(503,assertThrows(ResponseStatusException.class,()->solicitar()).getStatusCode().value());
  verify(repo,never()).save(any());
 }
}

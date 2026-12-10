package Policlinico.backend.auth;
import Policlinico.backend.usuario.*;
import Policlinico.backend.notificacion.NotificacionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.security.SecureRandom;
import java.time.*;
import java.util.*;

@Service
public class RecuperacionService {
 private final UsuarioRepository usuarios;
 private final RecuperacionRepository recuperaciones;
 private final PasswordEncoder encoder;
 private final NotificacionService correo;
 private final SecureRandom random = new SecureRandom();
 private final Clock clock;
 @org.springframework.beans.factory.annotation.Autowired
 public RecuperacionService(UsuarioRepository u, RecuperacionRepository r, PasswordEncoder e, NotificacionService n) { this(u,r,e,n,Clock.systemUTC()); }
 RecuperacionService(UsuarioRepository u, RecuperacionRepository r, PasswordEncoder e, NotificacionService n, Clock c) { usuarios=u; recuperaciones=r; encoder=e; correo=n; clock=c; }
 private Instant ahora() { return clock.instant(); }
 private Usuario usuario(String email) { return usuarios.bloquearCorreo(email.trim()).orElse(null); }
 private ResponseStatusException invalido() { return new ResponseStatusException(HttpStatus.BAD_REQUEST,"Código incorrecto o vencido. Ingresa el código correcto o solicita uno nuevo."); }
 @Transactional
 public Map<String,Object> solicitar(String email) {
  Usuario u=usuario(email);
  Instant now=ahora();
  if(u!=null) {
   Recuperacion r=recuperaciones.findById(u.getIdUser()).orElseGet(Recuperacion::new);
   if(r.enviado!=null && now.isBefore(r.enviado.plusSeconds(60))) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Espera un minuto antes de solicitar otro código.");
   String codigo=String.format("%06d",random.nextInt(1000000));
   r.usuarioId=u.getIdUser(); r.codigoHash=encoder.encode(codigo); r.permisoHash=null; r.intentos=0; r.enviado=now; r.vence=now.plusSeconds(300);
   if(!correo.enviar(u.getCorreo(),"Código para recuperar tu contraseña",
     "Tu código de recuperación es: "+codigo+"\n\nEs válido durante 5 minutos y solo puede usarse una vez. Si no solicitaste este cambio, ignora este mensaje.\nPoliclínico Chorrillos Salud"))
     throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"No se pudo enviar el correo. Inténtalo más tarde.");
   recuperaciones.save(r);
  }
  return Map.of("mensaje","Si el correo está registrado, recibirás un código de recuperación.","vence",now.plusSeconds(300).toString());
 }
 @Transactional(noRollbackFor=ResponseStatusException.class)
 public Map<String,String> verificar(String email,String codigo) {
  Usuario u=usuario(email);
  Recuperacion r=u==null?null:recuperaciones.findById(u.getIdUser()).orElse(null);
  if(r==null || !ahora().isBefore(r.vence) || r.intentos>=5 || r.permisoHash!=null) throw invalido();
  r.intentos++;
  if(!encoder.matches(codigo,r.codigoHash)) { recuperaciones.save(r); throw invalido(); }
  String permiso=UUID.randomUUID().toString()+UUID.randomUUID();
  r.permisoHash=encoder.encode(permiso); recuperaciones.save(r);
  return Map.of("permiso",permiso,"vence",r.vence.toString());
 }
 @Transactional
 public void cambiar(String email,String permiso,String clave) {
  if(clave.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"La contraseña es demasiado larga; utiliza como máximo 72 bytes.");
  Usuario u=usuario(email);
  Recuperacion r=u==null?null:recuperaciones.findById(u.getIdUser()).orElse(null);
  if(r==null || r.permisoHash==null || !ahora().isBefore(r.vence) || !encoder.matches(permiso,r.permisoHash)) throw invalido();
  u.setClaveHash(encoder.encode(clave)); usuarios.save(u); recuperaciones.delete(r);
 }
}

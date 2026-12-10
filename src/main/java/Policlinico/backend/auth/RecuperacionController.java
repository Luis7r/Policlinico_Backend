package Policlinico.backend.auth;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/auth/recuperacion")
public class RecuperacionController {
 private final RecuperacionService service;
 public RecuperacionController(RecuperacionService s) { service=s; }
 public record Correo(@NotBlank @Email @Size(max=150) String correo) {}
 public record Codigo(@NotBlank @Email @Size(max=150) String correo,@NotBlank @Pattern(regexp="[0-9]{6}") String codigo) {}
 public record Cambio(@NotBlank @Email @Size(max=150) String correo,@NotBlank @Size(max=100) String permiso,@NotBlank @Size(min=8,max=64) String clave) {}
 @PostMapping("/solicitar") public Map<String,Object> solicitar(@Valid @RequestBody Correo r) { return service.solicitar(r.correo()); }
 @PostMapping("/verificar") public Map<String,String> verificar(@Valid @RequestBody Codigo r) { return service.verificar(r.correo(),r.codigo()); }
 @PostMapping("/cambiar") public Map<String,String> cambiar(@Valid @RequestBody Cambio r) { service.cambiar(r.correo(),r.permiso(),r.clave()); return Map.of("mensaje","Contraseña actualizada. Ya puedes iniciar sesión."); }
}

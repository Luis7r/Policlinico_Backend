package Policlinico.backend.auth;
import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
@Component
public class RecuperacionSchema {
 private final JdbcTemplate jdbc;
 public RecuperacionSchema(JdbcTemplate jdbc) { this.jdbc=jdbc; }
 @PostConstruct
 public void inicializar() {
  jdbc.execute("CREATE TABLE IF NOT EXISTS recuperacion_clave (usuario_id INT PRIMARY KEY, codigo_hash VARCHAR(255) NOT NULL, permiso_hash VARCHAR(255), vence DATETIME(6), enviado DATETIME(6), intentos INT NOT NULL DEFAULT 0)");
 }
}

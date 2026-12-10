package Policlinico.backend.auth;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
@Table(name="recuperacion_clave")
public class Recuperacion {
 @Id @Column(name="usuario_id") public Integer usuarioId;
 @Column(name="codigo_hash",nullable=false) public String codigoHash;
 @Column(name="permiso_hash") public String permisoHash;
 public Instant vence;
 public Instant enviado;
 public int intentos;
}

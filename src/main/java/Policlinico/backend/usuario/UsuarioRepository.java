package Policlinico.backend.usuario;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from Usuario u where lower(u.correo) = lower(:correo)")
    Optional<Usuario> bloquearCorreo(@org.springframework.data.repository.query.Param("correo") String correo);

    boolean existsByCorreo(String correo);

    boolean existsByPaciente_NumDoc(String numDoc);

    boolean existsByMedico_CodMed(String codMed);

    boolean existsByEncargadoCitas_CodEncargado(String codEncargado);

    boolean existsByEmpleado_CodEmpleado(String codEmpleado);

    Optional<Usuario> findByCorreo(String correo);

    Optional<Usuario> findByPaciente_NumDoc(String numDoc);

    Optional<Usuario> findByMedico_CodMed(String codMed);

    Optional<Usuario> findByEncargadoCitas_CodEncargado(String codEncargado);

    Optional<Usuario> findByEmpleado_CodEmpleado(String codEmpleado);
}

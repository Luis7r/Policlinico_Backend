package Policlinico.backend.notificacion;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecordatorioCitaRepository extends JpaRepository<RecordatorioCita, Long> {
    Optional<RecordatorioCita> findByCita_CodCitaAndFechaProgramada(Integer codCita, LocalDate fechaProgramada);
}

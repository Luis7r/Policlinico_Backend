package Policlinico.backend.finanzas;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitudDevolucionRepository extends JpaRepository<SolicitudDevolucion, Integer> {
    Optional<SolicitudDevolucion> findByCita_CodCita(Integer codCita);
    List<SolicitudDevolucion> findByFechaSolicitudBetween(LocalDateTime inicio, LocalDateTime fin);
}

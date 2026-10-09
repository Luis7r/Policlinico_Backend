package Policlinico.backend.finanzas;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository<Pago, Integer> {
    Optional<Pago> findByCita_CodCita(Integer codCita);
    List<Pago> findByFechaPagoBetween(LocalDateTime inicio, LocalDateTime fin);
}

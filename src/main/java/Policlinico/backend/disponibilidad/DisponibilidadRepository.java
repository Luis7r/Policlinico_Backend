package Policlinico.backend.disponibilidad;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisponibilidadRepository extends JpaRepository<Disponibilidad, Integer> {

    List<Disponibilidad> findByEstado(EstadoDisponibilidad estado);

    List<Disponibilidad> findByEstadoAndHorario_FechaBetweenOrderByHorario_FechaAscHoraInicioAsc(
            EstadoDisponibilidad estado, LocalDate fechaInicio, LocalDate fechaFin);

    List<Disponibilidad> findByHorario_Fecha(LocalDate fecha);
    
    List<Disponibilidad> findByEstadoAndHorario_Medico_CodMed(
        EstadoDisponibilidad estado,
        String codMed);

    List<Disponibilidad> findByHorario_Medico_CodMed(String codMed);

    List<Disponibilidad> findByHorario_Medico_CodMedAndHorario_FechaIn(String codMed, Collection<LocalDate> fechas);
    
    List<Disponibilidad> findByEstadoAndHorario_FechaAndHorario_Medico_CodMed(
        EstadoDisponibilidad estado,
        LocalDate fecha,
        String codMed);

    boolean existsByHorario_CodHorAndHoraInicioAndHoraFin(Integer codHor, LocalTime horaInicio, LocalTime horaFin);

    Optional<Disponibilidad> findFirstByEstadoAndHorario_Medico_CodMedAndHorario_FechaAndHoraInicioAndHoraFin(
            EstadoDisponibilidad estado,
            String codMed,
            LocalDate fecha,
            LocalTime horaInicio,
            LocalTime horaFin);
}

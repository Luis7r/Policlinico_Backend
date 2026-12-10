package Policlinico.backend.notificacion;

import Policlinico.backend.cita.Cita;
import Policlinico.backend.cita.CitaRepository;
import Policlinico.backend.cita.EstadoCita;
import Policlinico.backend.usuario.Usuario;
import Policlinico.backend.usuario.UsuarioRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RecordatorioCitaScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(RecordatorioCitaScheduler.class);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final CitaRepository citas;
    private final UsuarioRepository usuarios;
    private final RecordatorioCitaRepository recordatorios;
    private final NotificacionService notificaciones;
    private final boolean habilitado;
    private final ZoneId zona;

    public RecordatorioCitaScheduler(
            CitaRepository citas,
            UsuarioRepository usuarios,
            RecordatorioCitaRepository recordatorios,
            NotificacionService notificaciones,
            @Value("${app.reminders.enabled:false}") boolean habilitado,
            @Value("${app.reminders.zone:America/Lima}") String zona) {
        this.citas = citas;
        this.usuarios = usuarios;
        this.recordatorios = recordatorios;
        this.notificaciones = notificaciones;
        this.habilitado = habilitado;
        this.zona = ZoneId.of(zona);
    }

    @Scheduled(fixedDelayString = "${app.reminders.delay-ms:900000}",
            initialDelayString = "${app.reminders.initial-delay-ms:30000}")
    public void enviarRecordatoriosDeManana() {
        if (!habilitado) return;
        LocalDate fecha = LocalDate.now(zona).plusDays(1);
        List<Cita> citasManana = citas.findByDisponibilidad_Horario_FechaAndEstadoIn(
                fecha, List.of(EstadoCita.REGISTRADA, EstadoCita.POSTERGADA));
        for (Cita cita : citasManana) enviarSiCorresponde(cita, fecha);
    }

    private void enviarSiCorresponde(Cita cita, LocalDate fecha) {
        Usuario usuario = usuarios.findByPaciente_NumDoc(cita.getPaciente().getNumDoc()).orElse(null);
        if (usuario == null || usuario.getCorreo() == null || usuario.getCorreo().isBlank()) return;

        LocalDateTime ahora = LocalDateTime.now(zona);
        RecordatorioCita registro = recordatorios
                .findByCita_CodCitaAndFechaProgramada(cita.getCodCita(), fecha).orElse(null);
        if (registro == null) {
            registro = new RecordatorioCita();
            registro.setCita(cita);
            registro.setFechaProgramada(fecha);
            registro.setIntentos(0);
        }
        if ("ENVIADO".equals(registro.getEstado()) || registro.getIntentos() >= 3) return;
        if ("ENVIANDO".equals(registro.getEstado()) && registro.getUltimoIntento() != null
                && registro.getUltimoIntento().isAfter(ahora.minusMinutes(20))) return;

        registro.setEstado("ENVIANDO");
        registro.setIntentos(registro.getIntentos() + 1);
        registro.setUltimoIntento(ahora);
        try {
            registro = recordatorios.saveAndFlush(registro);
        } catch (DataIntegrityViolationException otraInstanciaEnvio) {
            return;
        }

        boolean enviado = notificaciones.enviar(
                usuario.getCorreo(), "Recordatorio de tu cita médica",
                construirMensaje(cita, fecha));
        registro.setEstado(enviado ? "ENVIADO" : "ERROR");
        if (enviado) registro.setEnviadoEn(LocalDateTime.now(zona));
        recordatorios.save(registro);
        if (!enviado) LOGGER.warn("No se pudo enviar recordatorio para la cita {}", cita.getCodCita());
    }

    private String construirMensaje(Cita cita, LocalDate fecha) {
        var disponibilidad = cita.getDisponibilidad();
        var horario = disponibilidad.getHorario();
        var medico = horario.getMedico();
        return "Hola " + cita.getPaciente().getNombre() + ",\n\n"
                + "Te recordamos que tienes una cita médica mañana.\n\n"
                + "Fecha: " + fecha.format(FECHA) + "\n"
                + "Hora: " + disponibilidad.getHoraInicio().format(HORA) + " - "
                + disponibilidad.getHoraFin().format(HORA) + "\n"
                + "Especialidad: " + medico.getEspecialidad().getNombre() + "\n"
                + "Profesional: " + medico.getNombre() + " " + medico.getApellido() + "\n"
                + "Consultorio: " + (cita.getConsultorio() == null ? "Por confirmar" : cita.getConsultorio())
                + "\n\nPuedes consultar o gestionar tu cita desde el portal de atención.\n"
                + "Policlínico Chorrillos Salud";
    }
}

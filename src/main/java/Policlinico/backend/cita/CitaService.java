package Policlinico.backend.cita;

import Policlinico.backend.cita.dto.CitaResponse;
import Policlinico.backend.cita.dto.PostergarCitaRequest;
import Policlinico.backend.cita.dto.RegistrarCitaRequest;
import Policlinico.backend.cita.dto.ReasignarHorarioMedicoRequest;
import Policlinico.backend.cita.dto.ReasignarHorarioMedicoResponse;
import Policlinico.backend.codigo.CodigoIdentidad;
import Policlinico.backend.disponibilidad.Disponibilidad;
import Policlinico.backend.disponibilidad.DisponibilidadRepository;
import Policlinico.backend.disponibilidad.DisponibilidadService;
import Policlinico.backend.disponibilidad.EstadoDisponibilidad;
import Policlinico.backend.finanzas.EstadoPago;
import Policlinico.backend.finanzas.Pago;
import Policlinico.backend.finanzas.PagoRepository;
import Policlinico.backend.finanzas.SolicitudDevolucion;
import Policlinico.backend.finanzas.SolicitudDevolucionRepository;
import Policlinico.backend.medico.Medico;
import Policlinico.backend.notificacion.NotificacionService;
import Policlinico.backend.paciente.Paciente;
import Policlinico.backend.paciente.PacienteRepository;
import Policlinico.backend.usuario.Usuario;
import Policlinico.backend.usuario.UsuarioRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;

@Service
public class CitaService {

    private final CitaRepository citaRepository;
    private final DisponibilidadRepository disponibilidadRepository;
    private final PagoRepository pagoRepository;
    private final SolicitudDevolucionRepository devolucionRepository;
    private final PacienteRepository pacienteRepository;
    private final DisponibilidadService disponibilidadService;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionService notificacionService;

    public CitaService(
            CitaRepository citaRepository,
            DisponibilidadRepository disponibilidadRepository,
            PagoRepository pagoRepository,
            SolicitudDevolucionRepository devolucionRepository,
            PacienteRepository pacienteRepository,
            DisponibilidadService disponibilidadService,
            UsuarioRepository usuarioRepository,
            NotificacionService notificacionService) {
        this.citaRepository = citaRepository;
        this.disponibilidadRepository = disponibilidadRepository;
        this.pagoRepository = pagoRepository;
        this.devolucionRepository = devolucionRepository;
        this.pacienteRepository = pacienteRepository;
        this.disponibilidadService = disponibilidadService;
        this.usuarioRepository = usuarioRepository;
        this.notificacionService = notificacionService;
    }

    @Transactional(readOnly = true)
    public List<CitaResponse> listar(String numDoc) {
        List<Cita> citas = numDoc != null && !numDoc.isBlank()
                ? citaRepository.findByPaciente_NumDoc(numDoc)
                : citaRepository.findAll();
        return citas.stream()
                .map(cita -> toResponse(cita, correoRegistradoOpcional(cita.getPaciente()), null))
                .toList();
    }

    @Transactional(readOnly = true)
    public CitaResponse buscar(Integer codCita) {
        Cita cita = buscarCita(codCita);
        return toResponse(cita, correoRegistradoOpcional(cita.getPaciente()), null);
    }

    @Transactional(readOnly = true)
    public List<CitaResponse> listarPendientesMedico(String codMed) {
        return citaRepository
                .findByDisponibilidad_Horario_Medico_CodMedAndEstadoIn(
                        CodigoIdentidad.medico(codMed), List.of(EstadoCita.REGISTRADA, EstadoCita.POSTERGADA))
                .stream()
                .map(cita -> toResponse(cita, correoRegistradoOpcional(cita.getPaciente()), null))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CitaResponse> listarHistorialMedico(String codMed) {
        return citaRepository
                .findByDisponibilidad_Horario_Medico_CodMedAndEstadoIn(
                        CodigoIdentidad.medico(codMed), List.of(EstadoCita.ATENDIDA, EstadoCita.AUSENTE))
                .stream()
                .map(cita -> toResponse(cita, correoRegistradoOpcional(cita.getPaciente()), null))
                .toList();
    }

    @Transactional
    public CitaResponse registrar(RegistrarCitaRequest request) {
        String documento = CodigoIdentidad.documentoBase(request.getNumDoc());
        String codPaciente = CodigoIdentidad.paciente(documento);
        Paciente paciente = pacienteRepository.findById(codPaciente)
                .or(() -> pacienteRepository.findById(documento))
                .orElseThrow(() -> new IllegalArgumentException("No existe el paciente"));
        String correo = correoRegistrado(paciente);

        Disponibilidad disponibilidad = disponibilidadService.buscar(request.getCodDis());
        validarDisponible(disponibilidad);
        validarSinCrucePaciente(paciente, disponibilidad, null);

        disponibilidad.setEstado(EstadoDisponibilidad.RESERVADO);

        Cita cita = new Cita();
        cita.setPaciente(paciente);
        cita.setDisponibilidad(disponibilidad);
        cita.setEstado(EstadoCita.REGISTRADA);
        cita.setConsultorio(disponibilidad.getHorario().getConsultorio());
        cita = citaRepository.save(cita);
        registrarPago(cita, request);

        notificacionService.enviarAsync(
        correo,
        "Cita registrada",
        mensajeCita("Su cita fue registrada correctamente.", cita));

        return toResponse(cita, correo, true);
    }

    @Transactional
    public CitaResponse postergar(Integer codCita, PostergarCitaRequest request) {
        Cita cita = buscarCita(codCita);
        if (cita.getEstado() == EstadoCita.CANCELADA) {
            throw new IllegalArgumentException("No se puede postergar una cita cancelada");
        }

        validarAnticipacion(cita);

        String correo = correoRegistrado(cita.getPaciente());
        Disponibilidad anterior = cita.getDisponibilidad();
        Disponibilidad nueva = disponibilidadService.buscar(request.getNuevoCodDis());
        if (anterior.getCodDis().equals(nueva.getCodDis())) {
            throw new IllegalArgumentException("La nueva disponibilidad debe ser diferente a la actual");
        }

        validarDisponible(nueva);
        validarSinCrucePaciente(cita.getPaciente(), nueva, cita.getCodCita());
        anterior.setEstado(EstadoDisponibilidad.DISPONIBLE);
        nueva.setEstado(EstadoDisponibilidad.RESERVADO);

        cita.setDisponibilidad(nueva);
        cita.setEstado(EstadoCita.POSTERGADA);
        cita.setConsultorio(nueva.getHorario().getConsultorio());
        cita = citaRepository.save(cita);

        notificacionService.enviarAsync(
        correo,
        "Cita postergada",
        mensajeCita("Su cita fue postergada. Estos son los nuevos datos:", cita));

        return toResponse(cita, correo, true);
    }

    @Transactional
    public CitaResponse cancelar(Integer codCita, String motivo) {
        Cita cita = buscarCita(codCita);
        if (cita.getEstado() == EstadoCita.CANCELADA) {
             throw new IllegalArgumentException("La cita ya fue cancelada");
        }

        validarAnticipacion(cita);

        String correo = correoRegistrado(cita.getPaciente());
        cita.getDisponibilidad().setEstado(EstadoDisponibilidad.DISPONIBLE);
        cita.setEstado(EstadoCita.CANCELADA);
        cita = citaRepository.save(cita);
        crearSolicitudDevolucion(cita, motivo);

        notificacionService.enviarAsync(
        correo,
        "Cita cancelada",
        mensajeCita("Su cita fue cancelada.", cita) + mensajeMotivoCancelacion(motivo));

        return toResponse(cita, correo, true);
    }

    @Transactional
    public CitaResponse atender(Integer codCita) {
        Cita cita = buscarCita(codCita);
        if (cita.getEstado() == EstadoCita.CANCELADA) {
            throw new IllegalArgumentException("No se puede atender una cita cancelada");
        }
        if (cita.getEstado() == EstadoCita.ATENDIDA) {
            throw new IllegalArgumentException("La cita ya fue atendida");
        }
        cita.setEstado(EstadoCita.ATENDIDA);
        cita = citaRepository.save(cita);
        return toResponse(cita, correoRegistradoOpcional(cita.getPaciente()), null);
    }

    @Transactional
    public CitaResponse marcarAusente(Integer codCita) {
        Cita cita = buscarCita(codCita);
        if (cita.getEstado() == EstadoCita.CANCELADA) {
            throw new IllegalArgumentException("No se puede marcar como ausente una cita cancelada");
        }
        if (cita.getEstado() == EstadoCita.ATENDIDA) {
            throw new IllegalArgumentException("No se puede marcar como ausente una cita atendida");
        }
        cita.setEstado(EstadoCita.AUSENTE);
        cita = citaRepository.save(cita);
        return toResponse(cita, correoRegistradoOpcional(cita.getPaciente()), null);
    }

    @Transactional
    public ReasignarHorarioMedicoResponse reasignarHorarioMedico(ReasignarHorarioMedicoRequest request) {
        String codMedOrigen = CodigoIdentidad.medico(request.getCodMedOrigen());
        String codMedDestino = CodigoIdentidad.medico(request.getCodMedDestino());
        if (codMedOrigen.equals(codMedDestino)) {
            throw new IllegalArgumentException("El medico destino debe ser diferente al medico origen");
        }

        List<LocalDate> fechas = request.getFechas().stream()
                .filter(fecha -> fecha != null)
                .distinct()
                .sorted()
                .toList();
        if (fechas.isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar al menos una fecha");
        }

        List<Disponibilidad> origenes = disponibilidadRepository
                .findByHorario_Medico_CodMedAndHorario_FechaIn(codMedOrigen, fechas)
                .stream()
                .filter(disponibilidad -> disponibilidad.getEstado() != EstadoDisponibilidad.NO_DISPONIBLE)
                .sorted(Comparator
                        .comparing((Disponibilidad disponibilidad) -> disponibilidad.getHorario().getFecha())
                        .thenComparing(Disponibilidad::getHoraInicio))
                .toList();
        if (origenes.isEmpty()) {
            throw new IllegalArgumentException("El medico origen no tiene horarios activos en las fechas seleccionadas");
        }

        List<ParReasignacion> pares = new ArrayList<>();
        for (Disponibilidad origen : origenes) {
            Disponibilidad destino = disponibilidadRepository
                    .findFirstByEstadoAndHorario_Medico_CodMedAndHorario_FechaAndHoraInicioAndHoraFin(
                            EstadoDisponibilidad.DISPONIBLE,
                            codMedDestino,
                            origen.getHorario().getFecha(),
                            origen.getHoraInicio(),
                            origen.getHoraFin())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "El medico destino no tiene disponibilidad libre el %s de %s a %s"
                                    .formatted(
                                            origen.getHorario().getFecha(),
                                            origen.getHoraInicio(),
                                            origen.getHoraFin())));

            Cita cita = citaRepository
                    .findFirstByDisponibilidad_CodDisAndEstadoIn(
                            origen.getCodDis(), List.of(EstadoCita.REGISTRADA, EstadoCita.POSTERGADA))
                    .orElse(null);
            pares.add(new ParReasignacion(origen, destino, cita));
        }

        List<CitaResponse> citasReasignadas = new ArrayList<>();
        for (ParReasignacion par : pares) {
            par.origen().setEstado(EstadoDisponibilidad.NO_DISPONIBLE);
            disponibilidadRepository.save(par.origen());

            if (par.cita() == null) {
                continue;
            }

            validarSinCrucePaciente(par.cita().getPaciente(), par.destino(), par.cita().getCodCita());
            par.destino().setEstado(EstadoDisponibilidad.RESERVADO);
            disponibilidadRepository.save(par.destino());

            Cita cita = par.cita();
            cita.setDisponibilidad(par.destino());
            cita.setEstado(EstadoCita.POSTERGADA);
            cita.setConsultorio(par.destino().getHorario().getConsultorio());
            cita = citaRepository.save(cita);

            String correo = correoRegistradoOpcional(cita.getPaciente());
            notificacionService.enviarAsync(
                    correo,
                    "Cita reasignada a otro medico",
                    mensajeCita("Su cita fue reasignada por el encargado de citas. Estos son los nuevos datos:", cita));
            citasReasignadas.add(toResponse(cita, correo, true));
        }

        ReasignarHorarioMedicoResponse response = new ReasignarHorarioMedicoResponse();
        response.setBloquesReasignados(pares.size());
        response.setCitasReasignadas(citasReasignadas.size());
        response.setCitas(citasReasignadas);
        return response;
    }

    private Cita buscarCita(Integer codCita) {
        return citaRepository.findById(codCita)
                .orElseThrow(() -> new IllegalArgumentException("No existe la cita"));
    }

    private void validarDisponible(Disponibilidad disponibilidad) {
        if (disponibilidad.getEstado() != EstadoDisponibilidad.DISPONIBLE) {
            throw new IllegalArgumentException("La disponibilidad seleccionada no esta disponible");
        }
    }

    private void validarSinCrucePaciente(Paciente paciente, Disponibilidad disponibilidad, Integer codCitaExcluir) {
        long cruces = citaRepository.contarCrucesHorarioPaciente(
                paciente.getNumDoc(),
                disponibilidad.getHorario().getFecha(),
                disponibilidad.getHoraInicio(),
                disponibilidad.getHoraFin(),
                List.of(EstadoCita.REGISTRADA, EstadoCita.POSTERGADA),
                codCitaExcluir);
        if (cruces > 0) {
            throw new IllegalArgumentException(
                    "El paciente ya tiene una cita registrada o postergada en esa fecha y horario");
        }
    }
    
    private void validarAnticipacion(Cita cita) {

    LocalDateTime fechaHoraCita = LocalDateTime.of(
            cita.getDisponibilidad().getHorario().getFecha(),
            cita.getDisponibilidad().getHoraInicio());

    if (LocalDateTime.now().isAfter(fechaHoraCita.minusHours(24))) {
        throw new IllegalArgumentException(
                "Solo puede modificar o cancelar una cita con al menos 24 horas de anticipación.");
    }
}

    private String correoRegistrado(Paciente paciente) {
        Usuario usuario = usuarioRepository.findByPaciente_NumDoc(paciente.getNumDoc())
                .orElseThrow(() -> new IllegalArgumentException("El paciente no tiene correo registrado"));
        return usuario.getCorreo();
    }

    private String correoRegistradoOpcional(Paciente paciente) {
        return usuarioRepository.findByPaciente_NumDoc(paciente.getNumDoc())
                .map(Usuario::getCorreo)
                .orElse(null);
    }

    private String mensajeCita(String encabezado, Cita cita) {
        Disponibilidad disponibilidad = cita.getDisponibilidad();
        Medico medico = disponibilidad.getHorario().getMedico();
        return """
                %s

                Paciente: %s %s
                Fecha: %s
                Hora: %s - %s
                Medico: %s %s
                Especialidad: %s
                Consultorio: %s
                Estado: %s
                """.formatted(
                encabezado,
                cita.getPaciente().getNombre(),
                cita.getPaciente().getApellido(),
                disponibilidad.getHorario().getFecha(),
                disponibilidad.getHoraInicio(),
                disponibilidad.getHoraFin(),
                medico.getNombre(),
                medico.getApellido(),
                medico.getEspecialidad().getNombre(),
                cita.getConsultorio() != null ? cita.getConsultorio() : "-",
                cita.getEstado().name());
    }

    private String mensajeMotivoCancelacion(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            return "";
        }
        return "\nMotivo de cancelacion: " + motivo.trim() + "\n";
    }

    private void registrarPago(Cita cita, RegistrarCitaRequest request) {
        Pago pago = new Pago();
        pago.setCita(cita);
        pago.setMonto(cita.getDisponibilidad().getHorario().getMedico().getEspecialidad().getPrecio());
        pago.setMetodoPago(valorPago(request.getMetodoPago()));
        pago.setNumeroTarjeta(normalizarPago(request.getNumeroTarjeta()));
        pago.setReferenciaPago(normalizarPago(request.getReferenciaPago()));
        pago.setEstado(EstadoPago.PAGADO);
        pagoRepository.save(pago);
    }

    private void crearSolicitudDevolucion(Cita cita, String motivo) {
        Pago pago = pagoRepository.findByCita_CodCita(cita.getCodCita()).orElse(null);
        if (pago == null || devolucionRepository.findByCita_CodCita(cita.getCodCita()).isPresent()) {
            return;
        }
        pago.setEstado(EstadoPago.DEVOLUCION_SOLICITADA);
        pagoRepository.save(pago);

        SolicitudDevolucion devolucion = new SolicitudDevolucion();
        devolucion.setCita(cita);
        devolucion.setPago(pago);
        devolucion.setMonto(pago.getMonto());
        devolucion.setMotivo(normalizarPago(motivo));
        devolucionRepository.save(devolucion);
    }

    private String valorPago(String valor) {
        return valor == null || valor.isBlank() ? "TARJETA" : valor.trim().toUpperCase();
    }

    private String normalizarPago(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private CitaResponse toResponse(Cita cita, String correo, Boolean notificacionEnviada) {
        Disponibilidad disponibilidad = cita.getDisponibilidad();
        Medico medico = disponibilidad.getHorario().getMedico();

        CitaResponse response = new CitaResponse();
        response.setCodCita(cita.getCodCita());
        response.setEstado(cita.getEstado().name());
        response.setNumDoc(cita.getPaciente().getNumDoc());
        response.setPaciente(cita.getPaciente().getNombre() + " " + cita.getPaciente().getApellido());
        response.setCorreo(correo);
        response.setCodDis(disponibilidad.getCodDis());
        response.setFecha(disponibilidad.getHorario().getFecha());
        response.setHoraInicio(disponibilidad.getHoraInicio());
        response.setHoraFin(disponibilidad.getHoraFin());
        response.setCodMed(medico.getCodMed());
        response.setMedico(medico.getNombre() + " " + medico.getApellido());
        response.setEspecialidad(medico.getEspecialidad().getNombre());
        response.setPrecioEspecialidad(medico.getEspecialidad().getPrecio());
        response.setConsultorio(cita.getConsultorio());
        response.setNotificacionEnviada(notificacionEnviada);
        return response;
    }

    private record ParReasignacion(Disponibilidad origen, Disponibilidad destino, Cita cita) {
    }
    
    
}

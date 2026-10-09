package Policlinico.backend.finanzas;

import Policlinico.backend.empleado.Empleado;
import Policlinico.backend.empleado.EmpleadoService;
import Policlinico.backend.finanzas.dto.AccionDevolucionRequest;
import Policlinico.backend.finanzas.dto.DevolucionResponse;
import Policlinico.backend.finanzas.dto.FinanzasDashboardResponse;
import Policlinico.backend.finanzas.dto.PagoResponse;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FinanzasService {

    private final PagoRepository pagoRepository;
    private final SolicitudDevolucionRepository devolucionRepository;
    private final EmpleadoService empleadoService;

    public FinanzasService(PagoRepository pagoRepository, SolicitudDevolucionRepository devolucionRepository, EmpleadoService empleadoService) {
        this.pagoRepository = pagoRepository;
        this.devolucionRepository = devolucionRepository;
        this.empleadoService = empleadoService;
    }

    public List<PagoResponse> listarPagos(LocalDate fechaInicio, LocalDate fechaFin) {
        return pagoRepository.findByFechaPagoBetween(inicio(fechaInicio), fin(fechaFin)).stream()
                .map(this::toPagoResponse)
                .toList();
    }

    public List<DevolucionResponse> listarDevoluciones(
            EstadoDevolucion estado,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            Integer codEspe,
            String codMed) {
        return devolucionRepository.findByFechaSolicitudBetween(inicio(fechaInicio), fin(fechaFin)).stream()
                .filter(dev -> estado == null || dev.getEstado() == estado)
                .filter(dev -> codEspe == null || dev.getCita().getDisponibilidad().getHorario().getMedico().getEspecialidad().getCodEspe().equals(codEspe))
                .filter(dev -> codMed == null || codMed.isBlank() || dev.getCita().getDisponibilidad().getHorario().getMedico().getCodMed().equals(codMed))
                .map(this::toDevolucionResponse)
                .toList();
    }

    @Transactional
    public DevolucionResponse aprobar(Integer idSolicitud, AccionDevolucionRequest request) {
        SolicitudDevolucion devolucion = buscar(idSolicitud);
        if (devolucion.getEstado() != EstadoDevolucion.PENDIENTE) {
            throw new IllegalArgumentException("Solo se pueden aprobar solicitudes pendientes");
        }
        Empleado aprobador = empleadoService.buscar(request.getCodEmpleado());
        devolucion.setEstado(EstadoDevolucion.APROBADA);
        devolucion.setAprobador(aprobador);
        devolucion.setFechaAprobacion(LocalDateTime.now());
        devolucion.setObservacion(request.getObservacion());
        return toDevolucionResponse(devolucionRepository.save(devolucion));
    }

    @Transactional
    public DevolucionResponse rechazar(Integer idSolicitud, AccionDevolucionRequest request) {
        SolicitudDevolucion devolucion = buscar(idSolicitud);
        if (devolucion.getEstado() != EstadoDevolucion.PENDIENTE) {
            throw new IllegalArgumentException("Solo se pueden rechazar solicitudes pendientes");
        }
        Empleado aprobador = empleadoService.buscar(request.getCodEmpleado());
        devolucion.setEstado(EstadoDevolucion.RECHAZADA);
        devolucion.setAprobador(aprobador);
        devolucion.setFechaAprobacion(LocalDateTime.now());
        devolucion.setObservacion(request.getObservacion());
        return toDevolucionResponse(devolucionRepository.save(devolucion));
    }

    @Transactional
    public DevolucionResponse devolver(Integer idSolicitud, AccionDevolucionRequest request) {
        SolicitudDevolucion devolucion = buscar(idSolicitud);
        if (devolucion.getEstado() != EstadoDevolucion.APROBADA) {
            throw new IllegalArgumentException("Solo se pueden devolver solicitudes aprobadas");
        }
        Empleado cajero = empleadoService.buscar(request.getCodEmpleado());
        devolucion.setEstado(EstadoDevolucion.DEVUELTA);
        devolucion.setCajero(cajero);
        devolucion.setFechaDevolucion(LocalDateTime.now());
        devolucion.setNumeroTarjetaDestino(request.getNumeroTarjetaDestino());
        devolucion.setObservacion(request.getObservacion());
        devolucion.getPago().setEstado(EstadoPago.DEVUELTO);
        pagoRepository.save(devolucion.getPago());
        return toDevolucionResponse(devolucionRepository.save(devolucion));
    }

    public FinanzasDashboardResponse dashboard(LocalDate fechaInicio, LocalDate fechaFin) {
        List<Pago> pagos = pagoRepository.findByFechaPagoBetween(inicio(fechaInicio), fin(fechaFin));
        List<SolicitudDevolucion> devoluciones = devolucionRepository.findByFechaSolicitudBetween(inicio(fechaInicio), fin(fechaFin));
        FinanzasDashboardResponse response = new FinanzasDashboardResponse();
        response.setIngresos(sumarPagos(pagos));
        response.setCancelaciones(sumarDevoluciones(devoluciones));
        response.setDevolucionesRealizadas(sumarDevoluciones(devoluciones.stream().filter(d -> d.getEstado() == EstadoDevolucion.DEVUELTA).toList()));
        response.setPagosRegistrados((long) pagos.size());
        response.setSolicitudesPendientes(devoluciones.stream().filter(d -> d.getEstado() == EstadoDevolucion.PENDIENTE).count());
        response.setSolicitudesAprobadas(devoluciones.stream().filter(d -> d.getEstado() == EstadoDevolucion.APROBADA).count());
        response.setSolicitudesDevueltas(devoluciones.stream().filter(d -> d.getEstado() == EstadoDevolucion.DEVUELTA).count());
        return response;
    }

    private SolicitudDevolucion buscar(Integer idSolicitud) {
        return devolucionRepository.findById(idSolicitud)
                .orElseThrow(() -> new IllegalArgumentException("No existe la solicitud de devolucion"));
    }

    private LocalDateTime inicio(LocalDate fecha) {
        return (fecha != null ? fecha : LocalDate.of(2000, 1, 1)).atStartOfDay();
    }

    private LocalDateTime fin(LocalDate fecha) {
        return (fecha != null ? fecha : LocalDate.of(2100, 1, 1)).atTime(LocalTime.MAX);
    }

    private BigDecimal sumarPagos(List<Pago> pagos) {
        return pagos.stream().map(Pago::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumarDevoluciones(List<SolicitudDevolucion> devoluciones) {
        return devoluciones.stream().map(SolicitudDevolucion::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private PagoResponse toPagoResponse(Pago pago) {
        PagoResponse response = new PagoResponse();
        response.setIdPago(pago.getIdPago());
        response.setCodCita(pago.getCita().getCodCita());
        response.setMonto(pago.getMonto());
        response.setMetodoPago(pago.getMetodoPago());
        response.setNumeroTarjeta(pago.getNumeroTarjeta());
        response.setReferenciaPago(pago.getReferenciaPago());
        response.setEstado(pago.getEstado().name());
        response.setFechaPago(pago.getFechaPago());
        return response;
    }

    private DevolucionResponse toDevolucionResponse(SolicitudDevolucion dev) {
        var cita = dev.getCita();
        var medico = cita.getDisponibilidad().getHorario().getMedico();
        DevolucionResponse response = new DevolucionResponse();
        response.setIdSolicitud(dev.getIdSolicitud());
        response.setCodCita(cita.getCodCita());
        response.setIdPago(dev.getPago().getIdPago());
        response.setPaciente(cita.getPaciente().getNombre() + " " + cita.getPaciente().getApellido());
        response.setMedico(medico.getNombre() + " " + medico.getApellido());
        response.setCodMed(medico.getCodMed());
        response.setEspecialidad(medico.getEspecialidad().getNombre());
        response.setCodEspe(medico.getEspecialidad().getCodEspe());
        response.setFechaCita(cita.getDisponibilidad().getHorario().getFecha());
        response.setMonto(dev.getMonto());
        response.setMetodoPago(dev.getPago().getMetodoPago());
        response.setNumeroTarjetaPago(dev.getPago().getNumeroTarjeta());
        response.setNumeroTarjetaDestino(dev.getNumeroTarjetaDestino());
        response.setMotivo(dev.getMotivo());
        response.setEstado(dev.getEstado().name());
        response.setFechaSolicitud(dev.getFechaSolicitud());
        response.setFechaAprobacion(dev.getFechaAprobacion());
        response.setFechaDevolucion(dev.getFechaDevolucion());
        response.setAprobador(dev.getAprobador() != null ? dev.getAprobador().getNombre() + " " + dev.getAprobador().getApellido() : null);
        response.setCajero(dev.getCajero() != null ? dev.getCajero().getNombre() + " " + dev.getCajero().getApellido() : null);
        response.setObservacion(dev.getObservacion());
        return response;
    }
}

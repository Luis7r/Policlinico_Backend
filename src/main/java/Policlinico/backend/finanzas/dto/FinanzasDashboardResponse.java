package Policlinico.backend.finanzas.dto;

import java.math.BigDecimal;

public class FinanzasDashboardResponse {
    private BigDecimal ingresos;
    private BigDecimal cancelaciones;
    private BigDecimal devolucionesRealizadas;
    private Long pagosRegistrados;
    private Long solicitudesPendientes;
    private Long solicitudesAprobadas;
    private Long solicitudesDevueltas;

    public BigDecimal getIngresos() { return ingresos; }
    public void setIngresos(BigDecimal ingresos) { this.ingresos = ingresos; }
    public BigDecimal getCancelaciones() { return cancelaciones; }
    public void setCancelaciones(BigDecimal cancelaciones) { this.cancelaciones = cancelaciones; }
    public BigDecimal getDevolucionesRealizadas() { return devolucionesRealizadas; }
    public void setDevolucionesRealizadas(BigDecimal devolucionesRealizadas) { this.devolucionesRealizadas = devolucionesRealizadas; }
    public Long getPagosRegistrados() { return pagosRegistrados; }
    public void setPagosRegistrados(Long pagosRegistrados) { this.pagosRegistrados = pagosRegistrados; }
    public Long getSolicitudesPendientes() { return solicitudesPendientes; }
    public void setSolicitudesPendientes(Long solicitudesPendientes) { this.solicitudesPendientes = solicitudesPendientes; }
    public Long getSolicitudesAprobadas() { return solicitudesAprobadas; }
    public void setSolicitudesAprobadas(Long solicitudesAprobadas) { this.solicitudesAprobadas = solicitudesAprobadas; }
    public Long getSolicitudesDevueltas() { return solicitudesDevueltas; }
    public void setSolicitudesDevueltas(Long solicitudesDevueltas) { this.solicitudesDevueltas = solicitudesDevueltas; }
}

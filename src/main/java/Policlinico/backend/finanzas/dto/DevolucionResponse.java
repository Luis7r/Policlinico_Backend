package Policlinico.backend.finanzas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DevolucionResponse {
    private Integer idSolicitud;
    private Integer codCita;
    private Integer idPago;
    private String paciente;
    private String medico;
    private String codMed;
    private String especialidad;
    private Integer codEspe;
    private LocalDate fechaCita;
    private BigDecimal monto;
    private String metodoPago;
    private String numeroTarjetaPago;
    private String numeroTarjetaDestino;
    private String motivo;
    private String estado;
    private LocalDateTime fechaSolicitud;
    private LocalDateTime fechaAprobacion;
    private LocalDateTime fechaDevolucion;
    private String aprobador;
    private String cajero;
    private String observacion;

    public Integer getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(Integer idSolicitud) { this.idSolicitud = idSolicitud; }
    public Integer getCodCita() { return codCita; }
    public void setCodCita(Integer codCita) { this.codCita = codCita; }
    public Integer getIdPago() { return idPago; }
    public void setIdPago(Integer idPago) { this.idPago = idPago; }
    public String getPaciente() { return paciente; }
    public void setPaciente(String paciente) { this.paciente = paciente; }
    public String getMedico() { return medico; }
    public void setMedico(String medico) { this.medico = medico; }
    public String getCodMed() { return codMed; }
    public void setCodMed(String codMed) { this.codMed = codMed; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
    public Integer getCodEspe() { return codEspe; }
    public void setCodEspe(Integer codEspe) { this.codEspe = codEspe; }
    public LocalDate getFechaCita() { return fechaCita; }
    public void setFechaCita(LocalDate fechaCita) { this.fechaCita = fechaCita; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    public String getNumeroTarjetaPago() { return numeroTarjetaPago; }
    public void setNumeroTarjetaPago(String numeroTarjetaPago) { this.numeroTarjetaPago = numeroTarjetaPago; }
    public String getNumeroTarjetaDestino() { return numeroTarjetaDestino; }
    public void setNumeroTarjetaDestino(String numeroTarjetaDestino) { this.numeroTarjetaDestino = numeroTarjetaDestino; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDateTime fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }
    public LocalDateTime getFechaAprobacion() { return fechaAprobacion; }
    public void setFechaAprobacion(LocalDateTime fechaAprobacion) { this.fechaAprobacion = fechaAprobacion; }
    public LocalDateTime getFechaDevolucion() { return fechaDevolucion; }
    public void setFechaDevolucion(LocalDateTime fechaDevolucion) { this.fechaDevolucion = fechaDevolucion; }
    public String getAprobador() { return aprobador; }
    public void setAprobador(String aprobador) { this.aprobador = aprobador; }
    public String getCajero() { return cajero; }
    public void setCajero(String cajero) { this.cajero = cajero; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}

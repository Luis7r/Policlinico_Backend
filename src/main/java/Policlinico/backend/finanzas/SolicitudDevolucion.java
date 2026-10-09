package Policlinico.backend.finanzas;

import Policlinico.backend.cita.Cita;
import Policlinico.backend.empleado.Empleado;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitud_devolucion")
public class SolicitudDevolucion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idSolicitud")
    private Integer idSolicitud;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "codCita", referencedColumnName = "codCita")
    private Cita cita;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "idPago", referencedColumnName = "idPago")
    private Pago pago;

    @Column(name = "monto", nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(name = "motivo", length = 250)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 30)
    private EstadoDevolucion estado = EstadoDevolucion.PENDIENTE;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDateTime fechaSolicitud = LocalDateTime.now();

    @Column(name = "fecha_aprobacion")
    private LocalDateTime fechaAprobacion;

    @Column(name = "fecha_devolucion")
    private LocalDateTime fechaDevolucion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "codAprobador", referencedColumnName = "codEmpleado")
    private Empleado aprobador;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "codCajero", referencedColumnName = "codEmpleado")
    private Empleado cajero;

    @Column(name = "numero_tarjeta_destino", length = 30)
    private String numeroTarjetaDestino;

    @Column(name = "observacion", length = 250)
    private String observacion;

    public Integer getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(Integer idSolicitud) { this.idSolicitud = idSolicitud; }
    public Cita getCita() { return cita; }
    public void setCita(Cita cita) { this.cita = cita; }
    public Pago getPago() { return pago; }
    public void setPago(Pago pago) { this.pago = pago; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public EstadoDevolucion getEstado() { return estado; }
    public void setEstado(EstadoDevolucion estado) { this.estado = estado; }
    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDateTime fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }
    public LocalDateTime getFechaAprobacion() { return fechaAprobacion; }
    public void setFechaAprobacion(LocalDateTime fechaAprobacion) { this.fechaAprobacion = fechaAprobacion; }
    public LocalDateTime getFechaDevolucion() { return fechaDevolucion; }
    public void setFechaDevolucion(LocalDateTime fechaDevolucion) { this.fechaDevolucion = fechaDevolucion; }
    public Empleado getAprobador() { return aprobador; }
    public void setAprobador(Empleado aprobador) { this.aprobador = aprobador; }
    public Empleado getCajero() { return cajero; }
    public void setCajero(Empleado cajero) { this.cajero = cajero; }
    public String getNumeroTarjetaDestino() { return numeroTarjetaDestino; }
    public void setNumeroTarjetaDestino(String numeroTarjetaDestino) { this.numeroTarjetaDestino = numeroTarjetaDestino; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}

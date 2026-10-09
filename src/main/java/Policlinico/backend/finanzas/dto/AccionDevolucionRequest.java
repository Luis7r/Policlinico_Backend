package Policlinico.backend.finanzas.dto;

public class AccionDevolucionRequest {
    private String codEmpleado;
    private String numeroTarjetaDestino;
    private String observacion;

    public String getCodEmpleado() { return codEmpleado; }
    public void setCodEmpleado(String codEmpleado) { this.codEmpleado = codEmpleado; }
    public String getNumeroTarjetaDestino() { return numeroTarjetaDestino; }
    public void setNumeroTarjetaDestino(String numeroTarjetaDestino) { this.numeroTarjetaDestino = numeroTarjetaDestino; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}

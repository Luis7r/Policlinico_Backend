package Policlinico.backend.cita.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.time.LocalDate;
import java.util.List;

public class ReasignarHorarioMedicoRequest {

    @NotBlank
    private String codMedOrigen;

    @NotBlank
    private String codMedDestino;

    @NotEmpty
    private List<LocalDate> fechas;

    public String getCodMedOrigen() {
        return codMedOrigen;
    }

    public void setCodMedOrigen(String codMedOrigen) {
        this.codMedOrigen = codMedOrigen;
    }

    public String getCodMedDestino() {
        return codMedDestino;
    }

    public void setCodMedDestino(String codMedDestino) {
        this.codMedDestino = codMedDestino;
    }

    public List<LocalDate> getFechas() {
        return fechas;
    }

    public void setFechas(List<LocalDate> fechas) {
        this.fechas = fechas;
    }
}

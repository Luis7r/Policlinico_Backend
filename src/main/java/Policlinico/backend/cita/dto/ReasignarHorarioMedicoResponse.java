package Policlinico.backend.cita.dto;

import java.util.List;

public class ReasignarHorarioMedicoResponse {

    private Integer bloquesReasignados;
    private Integer citasReasignadas;
    private List<CitaResponse> citas;

    public Integer getBloquesReasignados() {
        return bloquesReasignados;
    }

    public void setBloquesReasignados(Integer bloquesReasignados) {
        this.bloquesReasignados = bloquesReasignados;
    }

    public Integer getCitasReasignadas() {
        return citasReasignadas;
    }

    public void setCitasReasignadas(Integer citasReasignadas) {
        this.citasReasignadas = citasReasignadas;
    }

    public List<CitaResponse> getCitas() {
        return citas;
    }

    public void setCitas(List<CitaResponse> citas) {
        this.citas = citas;
    }
}

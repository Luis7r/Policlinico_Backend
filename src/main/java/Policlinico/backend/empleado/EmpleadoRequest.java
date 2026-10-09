package Policlinico.backend.empleado;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class EmpleadoRequest {
    private String codEmpleado;
    @NotBlank private String nombre;
    @NotBlank private String apellido;
    private String sexo;
    @NotBlank private String tipoEmpleado;
    @NotBlank private String area;
    @Email @NotBlank private String correo;
    @NotBlank private String clave;

    public String getCodEmpleado() { return codEmpleado; }
    public void setCodEmpleado(String codEmpleado) { this.codEmpleado = codEmpleado; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }
    public String getTipoEmpleado() { return tipoEmpleado; }
    public void setTipoEmpleado(String tipoEmpleado) { this.tipoEmpleado = tipoEmpleado; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
}

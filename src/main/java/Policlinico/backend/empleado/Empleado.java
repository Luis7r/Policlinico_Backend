package Policlinico.backend.empleado;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "empleado")
public class Empleado {

    @Id
    @Column(name = "codEmpleado", length = 12)
    private String codEmpleado;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "apellido", nullable = false, length = 100)
    private String apellido;

    @Column(name = "sexo", length = 1)
    private String sexo;

    @Column(name = "tipo_empleado", nullable = false, length = 40)
    private String tipoEmpleado;

    @Column(name = "area", nullable = false, length = 60)
    private String area;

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
}

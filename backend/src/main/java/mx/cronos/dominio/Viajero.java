package mx.cronos.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "viajeros")
public class Viajero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String especialidad;

    @Column(name = "nivel_autorizacion")
    private Integer nivelAutorizacion;

    @Column(name = "anio_origen")
    private Integer anioOrigen;

    private boolean activo = true;
    private int experiencia;

    public String getRango() {
        return Catalogos.rango(experiencia);
    }

    public boolean esAgenteCorreccion() {
        return Catalogos.AGENTE_CORRECCION.equals(especialidad);
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
    public Integer getNivelAutorizacion() { return nivelAutorizacion; }
    public void setNivelAutorizacion(Integer nivelAutorizacion) { this.nivelAutorizacion = nivelAutorizacion; }
    public Integer getAnioOrigen() { return anioOrigen; }
    public void setAnioOrigen(Integer anioOrigen) { this.anioOrigen = anioOrigen; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public int getExperiencia() { return experiencia; }
    public void setExperiencia(int experiencia) { this.experiencia = experiencia; }
}

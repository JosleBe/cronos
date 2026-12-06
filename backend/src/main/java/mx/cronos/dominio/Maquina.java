package mx.cronos.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "maquinas")
public class Maquina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String modelo;
    private String tipo;
    private Integer capacidad;

    @Column(name = "autonomia_anios")
    private Integer autonomiaAnios;

    private String estado;
    private int integridad = 100;

    public Long getId() { return id; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Integer getCapacidad() { return capacidad; }
    public void setCapacidad(Integer capacidad) { this.capacidad = capacidad; }
    public Integer getAutonomiaAnios() { return autonomiaAnios; }
    public void setAutonomiaAnios(Integer autonomiaAnios) { this.autonomiaAnios = autonomiaAnios; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getIntegridad() { return integridad; }
    public void setIntegridad(int integridad) { this.integridad = integridad; }
}

package mx.cronos.simulacion;

import java.util.List;

/** Resultado de las acciones de la simulación. */
public final class Informe {

    private Informe() {
    }

    public record Accion(boolean exito, String mensaje, Integer probabilidad) {
    }

    public record ArtefactoRecuperado(String nombre, String rareza, String ubicacion) {
    }

    public record ParadojaGenerada(String tipo, int severidad, String descripcion) {
    }

    public record EstadoMaquina(String modelo, int desgaste, int integridad, String estado) {
    }

    public record EstadoViajero(String nombre, int xp, String rango, boolean ascenso) {
    }

    public record Regreso(String codigo, boolean exito, int probExito, List<String> eventos,
            List<ArtefactoRecuperado> artefactos, List<ParadojaGenerada> paradojas,
            EstadoMaquina maquina, EstadoViajero viajero, boolean varado) {
    }
}

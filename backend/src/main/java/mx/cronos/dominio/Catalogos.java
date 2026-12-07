package mx.cronos.dominio;

import java.util.List;
import java.util.Map;

/** Valores permitidos para los campos de tipo lista y la tabla de rangos. */
public final class Catalogos {

    private Catalogos() {
    }

    public static final List<String> ESPECIALIDADES =
            List.of("Historiador", "Ingeniero temporal", "Biólogo", "Diplomático", "Agente de corrección");
    public static final List<String> TIPOS_MAQUINA =
            List.of("Cápsula", "Portal estacionario", "Esfera de taquiones", "Reloj de bolsillo");
    public static final List<String> ESTADOS_MAQUINA =
            List.of("Operativa", "En mantenimiento", "Averiada", "Perdida en el tiempo");
    public static final List<String> NIVELES_RIESGO = List.of("Bajo", "Medio", "Alto", "Extremo");
    public static final List<String> ESTADOS_EXPEDICION = List.of("Planeada", "En curso", "Completada", "Abortada");
    public static final List<String> TIPOS_PARADOJA =
            List.of("Bucle causal", "Paradoja del abuelo", "Efecto mariposa", "Duplicación", "Anacronismo");
    public static final List<String> RAREZAS = List.of("Común", "Raro", "Único", "Imposible");

    public static final String AGENTE_CORRECCION = "Agente de corrección";
    public static final String OPERATIVA = "Operativa";
    public static final String AVERIADA = "Averiada";
    public static final String PERDIDA = "Perdida en el tiempo";
    public static final String PLANEADA = "Planeada";
    public static final String EN_CURSO = "En curso";
    public static final String COMPLETADA = "Completada";
    public static final String ABORTADA = "Abortada";
    public static final String EXTREMO = "Extremo";

    /** Rango mínimo de experiencia → nombre del rango, de mayor a menor. */
    public record Rango(int minimo, String nombre) {
    }

    public static final List<Rango> RANGOS = List.of(
            new Rango(600, "Leyenda"),
            new Rango(300, "Guardián del tiempo"),
            new Rango(150, "Veterano"),
            new Rango(50, "Cronauta"),
            new Rango(0, "Recluta"));

    public static String rango(int experiencia) {
        return RANGOS.stream().filter(r -> experiencia >= r.minimo()).findFirst().orElseThrow().nombre();
    }

    /** Factor numérico de riesgo (1 = Bajo … 4 = Extremo). */
    public static int factorRiesgo(String nivel) {
        int i = NIVELES_RIESGO.indexOf(nivel);
        return i < 0 ? 2 : i + 1;
    }

    public static Map<String, Object> comoMapa(int anioActual) {
        return Map.of(
                "especialidades", ESPECIALIDADES,
                "tiposMaquina", TIPOS_MAQUINA,
                "estadosMaquina", ESTADOS_MAQUINA,
                "nivelesRiesgo", NIVELES_RIESGO,
                "estadosExpedicion", ESTADOS_EXPEDICION,
                "tiposParadoja", TIPOS_PARADOJA,
                "rarezas", RAREZAS,
                "rangos", RANGOS,
                "roles", java.util.Arrays.stream(Rol.values()).map(Enum::name).toList(),
                "anioActual", anioActual);
    }
}

package mx.cronos.simulacion;

import mx.cronos.dominio.Catalogos;

/** Fórmulas de la simulación. Funciones puras para poder probarlas de forma aislada. */
public final class Probabilidades {

    private Probabilidades() {
    }

    static double acotar(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    /** Probabilidad de que una misión se complete con éxito. */
    public static double exitoMision(int nivelAutorizacion, int factorRiesgo, int experiencia) {
        return acotar(0.55 + nivelAutorizacion * 0.08 - factorRiesgo * 0.1 + Math.min(0.15, experiencia / 1000.0), 0.1, 0.95);
    }

    /** Probabilidad de que una misión provoque una paradoja. */
    public static double paradoja(int factorRiesgo, boolean exito) {
        return acotar(0.15 * factorRiesgo + (exito ? 0 : 0.2), 0, 0.9);
    }

    /** Probabilidad de que un agente corrija una paradoja. */
    public static double resolverParadoja(int nivelAutorizacion, boolean agenteCorreccion, int experiencia, int severidad) {
        return acotar(0.35 + nivelAutorizacion * 0.1 + (agenteCorreccion ? 0.2 : 0)
                + Math.min(0.1, experiencia / 2000.0) - severidad * 0.05, 0.05, 0.95);
    }

    /** Puntos de integridad que pierde una máquina en un salto. {@code azar} va de 2 a 6. */
    public static int desgaste(int factorRiesgo, long distanciaAnios, boolean exito, int azar) {
        return (int) Math.round(4 + factorRiesgo * azar + Math.log10(distanciaAnios + 1) * 2 + (exito ? 0 : 10));
    }

    /** Estado resultante de una máquina según su integridad. */
    public static String estadoMaquina(int integridad, int factorRiesgo) {
        if (integridad == 0 && factorRiesgo >= 3) return Catalogos.PERDIDA;
        if (integridad < 35) return Catalogos.AVERIADA;
        return Catalogos.OPERATIVA;
    }

    /** Estabilidad de la línea temporal: 100% menos 2 puntos por cada punto de severidad abierta. */
    public static int estabilidad(long severidadAbierta) {
        return (int) Math.max(0, 100 - severidadAbierta * 2);
    }

    /** Rareza de un artefacto a partir de una tirada entre 0 y 1 y el riesgo del destino. */
    public static String rareza(double tirada, int factorRiesgo) {
        double r = tirada + factorRiesgo * 0.08;
        if (r < 0.5) return "Común";
        if (r < 0.8) return "Raro";
        if (r < 0.97) return "Único";
        return "Imposible";
    }

    public static int porcentaje(double p) {
        return (int) Math.round(p * 100);
    }
}

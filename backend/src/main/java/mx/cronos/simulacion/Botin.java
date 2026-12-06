package mx.cronos.simulacion;

import java.util.List;
import java.util.Map;

/** Objetos y paradojas posibles según la era del destino. */
final class Botin {

    private Botin() {
    }

    private record Era(int hasta, List<String> objetos) {
    }

    private static final List<Era> ERAS = List.of(
            new Era(-10000, List.of("Diente de tiranosaurio", "Ámbar con insecto", "Helecho gigante prensado", "Fragmento de meteorito", "Pluma de dromeosaurio")),
            new Era(500, List.of("Ánfora de vino", "Pergamino sellado", "Moneda de bronce", "Tablilla cuneiforme", "Lámpara de aceite", "Figurilla de barro")),
            new Era(1500, List.of("Navaja de obsidiana", "Códice pintado", "Astrolabio", "Semillas de cacao", "Espada de hierro", "Mapa medieval")),
            new Era(2027, List.of("Daguerrotipo", "Reloj de bolsillo", "Boleto de época", "Carta manuscrita", "Periódico del día", "Disco de vinilo")),
            new Era(Integer.MAX_VALUE, List.of("Chip de memoria líquida", "Moneda sin denominación", "Dron plegable", "Planta sintética", "Holograma informativo")));

    static List<String> objetosPara(int anio) {
        return ERAS.stream().filter(e -> anio < e.hasta()).findFirst().orElseThrow().objetos();
    }

    static final Map<String, List<String>> PARADOJAS = Map.of(
            "Bucle causal", List.of("Un objeto traído de regreso resulta ser la causa de su propia existencia.",
                    "El viajero encontró instrucciones escritas con su propia letra."),
            "Paradoja del abuelo", List.of("El viajero impidió accidentalmente el encuentro de dos de sus ancestros.",
                    "Un registro civil indica que el viajero nunca nació."),
            "Efecto mariposa", List.of("Un cambio menor alteró el clima del presente durante varias horas.",
                    "El nombre de una ciudad cambió en la cartografía moderna."),
            "Duplicación", List.of("Existen dos registros simultáneos del mismo viajero en el archivo.",
                    "El artefacto apareció también en la colección de un museo del presente."),
            "Anacronismo", List.of("Un habitante local conservó tecnología que no corresponde a su época.",
                    "Una pintura de la época muestra al viajero con su uniforme."));
}

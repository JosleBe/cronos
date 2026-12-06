package mx.cronos.simulacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import mx.cronos.dominio.Catalogos;
import org.junit.jupiter.api.Test;

class ProbabilidadesTest {

    @Test
    void exitoMisionCombinaNivelRiesgoYExperiencia() {
        // 0.55 + 3*0.08 - 2*0.1 + min(0.15, 120/1000) = 0.71
        assertThat(Probabilidades.exitoMision(3, 2, 120)).isCloseTo(0.71, within(1e-9));
    }

    @Test
    void exitoMisionSeAcotaEntre10y95PorCiento() {
        assertThat(Probabilidades.exitoMision(5, 1, 5000)).isEqualTo(0.95);
        assertThat(Probabilidades.exitoMision(1, 4, 0)).isGreaterThanOrEqualTo(0.1);
    }

    @Test
    void elFracasoAumentaLaProbabilidadDeParadoja() {
        assertThat(Probabilidades.paradoja(2, false)).isGreaterThan(Probabilidades.paradoja(2, true));
        assertThat(Probabilidades.paradoja(4, false)).isLessThanOrEqualTo(0.9);
    }

    @Test
    void agenteDeCorreccionTieneVentajaAlResolver() {
        double especialista = Probabilidades.resolverParadoja(3, true, 0, 5);
        double otro = Probabilidades.resolverParadoja(3, false, 0, 5);
        assertThat(especialista - otro).isCloseTo(0.2, within(1e-9));
    }

    @Test
    void desgasteCreceConRiesgoDistanciaYFracaso() {
        int base = Probabilidades.desgaste(1, 100, true, 4);
        assertThat(Probabilidades.desgaste(4, 100, true, 4)).isGreaterThan(base);
        assertThat(Probabilidades.desgaste(1, 1_000_000, true, 4)).isGreaterThan(base);
        assertThat(Probabilidades.desgaste(1, 100, false, 4)).isEqualTo(base + 10);
    }

    @Test
    void estadoMaquinaSegunIntegridad() {
        assertThat(Probabilidades.estadoMaquina(80, 4)).isEqualTo(Catalogos.OPERATIVA);
        assertThat(Probabilidades.estadoMaquina(20, 1)).isEqualTo(Catalogos.AVERIADA);
        assertThat(Probabilidades.estadoMaquina(0, 1)).isEqualTo(Catalogos.AVERIADA);
        assertThat(Probabilidades.estadoMaquina(0, 3)).isEqualTo(Catalogos.PERDIDA);
    }

    @Test
    void estabilidadNuncaEsNegativa() {
        assertThat(Probabilidades.estabilidad(0)).isEqualTo(100);
        assertThat(Probabilidades.estabilidad(13)).isEqualTo(74);
        assertThat(Probabilidades.estabilidad(80)).isZero();
    }

    @Test
    void rarezaSubeConElRiesgo() {
        assertThat(Probabilidades.rareza(0.1, 1)).isEqualTo("Común");
        assertThat(Probabilidades.rareza(0.6, 1)).isEqualTo("Raro");
        assertThat(Probabilidades.rareza(0.99, 4)).isEqualTo("Imposible");
    }
}

package mx.cronos.dominio;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CatalogosTest {

    @ParameterizedTest
    @CsvSource({"0, Recluta", "49, Recluta", "50, Cronauta", "150, Veterano", "300, Guardián del tiempo", "600, Leyenda", "9999, Leyenda"})
    void rangoSegunExperiencia(int xp, String esperado) {
        assertThat(Catalogos.rango(xp)).isEqualTo(esperado);
    }

    @Test
    void factorRiesgoVaDe1a4() {
        assertThat(Catalogos.factorRiesgo("Bajo")).isEqualTo(1);
        assertThat(Catalogos.factorRiesgo("Extremo")).isEqualTo(4);
        assertThat(Catalogos.factorRiesgo("Desconocido")).isEqualTo(2);
    }
}

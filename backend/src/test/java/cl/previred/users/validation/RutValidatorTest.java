package cl.previred.users.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class RutValidatorTest {

    @ParameterizedTest(name = "RUT {0} => DV {1}")
    @CsvSource({
            "12345678, 5",
            "9876543, 3",
            "15678234, 3",
            "1, 9",
            "11111111, 1"
    })
    @DisplayName("Calcula correctamente el dígito verificador (módulo 11)")
    void calculaDvCorrecto(long rut, String dvEsperado) {
        assertThat(RutValidator.calcularDv(rut)).isEqualTo(dvEsperado);
    }

    @Test
    @DisplayName("Retorna K cuando el módulo 11 da 10")
    void retornaKCuandoCorresponde() {
        assertThat(RutValidator.calcularDv(20347878L)).isEqualTo("K");
    }
}

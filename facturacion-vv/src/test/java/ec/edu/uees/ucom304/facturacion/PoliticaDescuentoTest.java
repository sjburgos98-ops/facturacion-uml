package ec.edu.uees.ucom304.facturacion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("RF07 - PoliticaDescuento (límite de 10 %)")
class PoliticaDescuentoTest {

    private final PoliticaDescuento politica =
            new PoliticaDescuento(new BigDecimal("10"), LocalDateTime.of(2026, 1, 1, 0, 0));

    // CP-03: valores alrededor del límite. 10 y 10.00 deben dar lo mismo.
    @ParameterizedTest(name = "CP-03 [{index}] {0} % -> permitido sin gerente = {1}")
    @CsvSource({
            "0.01,  true",
            "9.99,  true",
            "10,    true",
            "10.00, true",
            "10.01, false",
            "15,    false",
            "100,   false"
    })
    void cp03_frontera_del_limite(String porcentaje, boolean esperado) {
        assertEquals(esperado, politica.permite(new BigDecimal(porcentaje)));
    }
}

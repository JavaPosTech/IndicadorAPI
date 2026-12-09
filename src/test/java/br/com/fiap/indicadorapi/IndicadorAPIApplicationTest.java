package br.com.fiap.indicadorapi;

import br.com.fiap.indicadorapi.config.AbstractControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class IndicadorAPIApplicationTest extends AbstractControllerTest {

    @Test
    void healthTest() throws Exception {
        testGet("/actuator/health");
    }
}
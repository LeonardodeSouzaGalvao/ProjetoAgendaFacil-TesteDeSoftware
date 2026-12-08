package br.agendafacil;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Teste de fumaça: garante que a aplicação sobe com o perfil de teste.
 */
@SpringBootTest
@ActiveProfiles("test")
class AgendaFacilApplicationTests {

    @Test
    void contextLoads() {
    }
}

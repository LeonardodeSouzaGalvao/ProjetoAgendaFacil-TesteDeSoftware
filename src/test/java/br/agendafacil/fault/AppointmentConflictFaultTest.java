package br.agendafacil.fault;

import br.agendafacil.repository.AppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * FI-2: falha no banco durante a validação de conflito de horário (RF02 + RN07).
 *
 * <p>O mock lança {@link DataAccessResourceFailureException} no
 * {@code existsConflict()}, no meio da cadeia de validações RN01 → RN02 → RN03 →
 * RN04 → save. A resposta deve ser 503 SERVICO_INDISPONIVEL, o {@code save()}
 * nunca pode ser chamado e o banco deve continuar exatamente como estava.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AppointmentConflictFaultTest {

    @MockitoBean
    AppointmentRepository appointmentRepository;

    @Autowired
    JdbcTemplate jdbc;

    @LocalServerPort
    int port;

    @BeforeEach
    void limparAgendamentos() {
        jdbc.update("DELETE FROM appointment");
    }

    @Test
    void falhaNaValidacaoDeConflitoNaoSalvaNemAlteraOBanco() {
        int antes = contarAgendamentos();

        when(appointmentRepository.existsConflict(any(), any()))
                .thenThrow(new DataAccessResourceFailureException("banco indisponível"));

        given().port(port).contentType("application/json")
                .body("{\"clientName\":\"Ana\",\"clientContact\":\"3199\",\"serviceId\":1,\"startTime\":\"2030-01-10T10:00:00\"}")
                .when().post("/appointments")
                .then().statusCode(503)
                .body("error", equalTo("SERVICO_INDISPONIVEL"))
                .body("message", notNullValue())
                .body("timestamp", notNullValue());

        verify(appointmentRepository, never()).save(any());
        assertEquals(antes, contarAgendamentos(),
                "RN07: com a falha na validação, nada pode ser gravado");
    }

    private int contarAgendamentos() {
        Integer total = jdbc.queryForObject("select count(*) from appointment", Integer.class);
        return total == null ? 0 : total;
    }
}

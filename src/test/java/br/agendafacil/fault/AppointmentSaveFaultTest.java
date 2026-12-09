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
import static org.mockito.Mockito.when;

/**
 * FI-1: falha no banco durante a gravação do agendamento (RF02).
 *
 * <p>O {@link AppointmentRepository} é trocado por um mock do Mockito que lança
 * {@link DataAccessResourceFailureException} no {@code save()}, simulando o banco
 * fora do ar na hora de gravar. A resposta deve ser 503 SERVICO_INDISPONIVEL no
 * formato único de erro e, pela RN07, nenhum agendamento pode ficar gravado.
 * A consistência é checada com {@link JdbcTemplate}, que lê o banco sem passar
 * pelo mock.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AppointmentSaveFaultTest {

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
    void falhaAoSalvarNaoDeixaAgendamentoNoBanco() {
        int antes = contarAgendamentos();

        when(appointmentRepository.existsConflict(any(), any())).thenReturn(false);
        when(appointmentRepository.save(any()))
                .thenThrow(new DataAccessResourceFailureException("banco indisponível"));

        given().port(port).contentType("application/json")
                .body("{\"clientName\":\"Ana\",\"clientContact\":\"3199\",\"serviceId\":1,\"startTime\":\"2030-01-10T10:00:00\"}")
                .when().post("/appointments")
                .then().statusCode(503)
                .body("error", equalTo("SERVICO_INDISPONIVEL"))
                .body("message", notNullValue())
                .body("timestamp", notNullValue());

        assertEquals(antes, contarAgendamentos(),
                "RN07: com a falha no save, nenhum agendamento pode ficar gravado");
    }

    private int contarAgendamentos() {
        Integer total = jdbc.queryForObject("select count(*) from appointment", Integer.class);
        return total == null ? 0 : total;
    }
}

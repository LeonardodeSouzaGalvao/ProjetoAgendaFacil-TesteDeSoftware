package br.agendafacil.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

/**
 * Testes de API de RF01, RF03 e do formato único de erro (GlobalExceptionHandler).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ConsultasApiTest {

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void limparAgendamentos() {
        jdbc.update("DELETE FROM appointment");
    }

    // ---------- RF01 ----------

    @Test
    void rf01ListaOsTresServicosDoSeed() {
        given().port(port)
                .when().get("/services")
                .then().statusCode(200)
                .body("$", hasSize(3))
                .body("id", contains(1, 2, 3))
                .body("name", contains("Corte de cabelo", "Barba", "Corte + barba"))
                .body("[0].description", equalTo("Corte masculino ou feminino"))
                .body("[0].price", equalTo(40.0f))
                .body("durationMinutes", contains(30, 30, 60));
    }

    // ---------- RF03 ----------

    @Test
    void rf03ListaVaziaQuandoNaoHaAgendamentos() {
        given().port(port)
                .when().get("/appointments")
                .then().statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void rf03ListaOrdenadaPorStartTime() {
        criar(1, "2030-01-10T15:00:00");
        criar(2, "2030-01-10T09:00:00");
        criar(3, "2030-01-10T12:00:00");

        given().port(port)
                .when().get("/appointments")
                .then().statusCode(200)
                .body("$", hasSize(3))
                .body("startTime", contains("2030-01-10T09:00:00", "2030-01-10T12:00:00", "2030-01-10T15:00:00"))
                .body("serviceId", contains(2, 3, 1));
    }

    @Test
    void rf03ConsultaPorIdRetornaOAgendamentoCompleto() {
        int id = criar(3, "2030-02-01T10:00:00");

        given().port(port)
                .when().get("/appointments/{id}", id)
                .then().statusCode(200)
                .body("id", equalTo(id))
                .body("clientName", equalTo("Ana Souza"))
                .body("clientContact", equalTo("31999999999"))
                .body("serviceId", equalTo(3))
                .body("serviceName", equalTo("Corte + barba"))
                .body("startTime", equalTo("2030-02-01T10:00:00"))
                .body("endTime", equalTo("2030-02-01T11:00:00"))
                .body("status", equalTo("CONFIRMADO"));
    }

    @Test
    void rf03IdInexistenteRetorna404NoFormatoPadrao() {
        given().port(port)
                .when().get("/appointments/{id}", 999999)
                .then().statusCode(404)
                .body("error", equalTo("AGENDAMENTO_NAO_ENCONTRADO"))
                .body("message", notNullValue())
                .body("timestamp", notNullValue())
                .body("trace", nullValue());
    }

    @Test
    void rf03IdNaoNumericoRetorna400() {
        given().port(port)
                .when().get("/appointments/abc")
                .then().statusCode(400)
                .body("error", equalTo("DADOS_INVALIDOS"));
    }

    // ---------- Tratamento de erros (contrato) ----------

    @Test
    void nomeVazioRetorna400DadosInvalidos() {
        given().port(port).contentType("application/json")
                .body("""
                        {"clientName":" ","clientContact":"3199","serviceId":1,"startTime":"2030-01-10T10:00:00"}
                        """)
                .when().post("/appointments")
                .then().statusCode(400)
                .body("error", equalTo("DADOS_INVALIDOS"))
                .body("message", notNullValue());
    }

    @Test
    void jsonMalFormadoRetorna400DadosInvalidos() {
        given().port(port).contentType("application/json")
                .body("{\"clientName\":\"Ana\",\"startTime\":\"nao-e-data\"}")
                .when().post("/appointments")
                .then().statusCode(400)
                .body("error", equalTo("DADOS_INVALIDOS"));
    }

    @Test
    void erroDeNegocioSegueFormatoPadrao() {
        criar(3, "2030-03-01T10:00:00");

        given().port(port).contentType("application/json")
                .body(corpo(1, "2030-03-01T10:30:00"))
                .when().post("/appointments")
                .then().statusCode(409)
                .body("error", equalTo("HORARIO_INDISPONIVEL"))
                .body("message", equalTo("O horário solicitado não está disponível."))
                .body("timestamp", notNullValue());
    }

    private int criar(int serviceId, String startTime) {
        return given().port(port).contentType("application/json")
                .body(corpo(serviceId, startTime))
                .when().post("/appointments")
                .then().statusCode(201)
                .extract().path("id");
    }

    private String corpo(int serviceId, String startTime) {
        return """
                {"clientName":"Ana Souza","clientContact":"31999999999","serviceId":%d,"startTime":"%s"}
                """.formatted(serviceId, startTime);
    }
}

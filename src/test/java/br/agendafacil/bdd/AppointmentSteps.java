package br.agendafacil.bdd;

import java.util.List;

import br.agendafacil.repository.AppointmentRepository;
import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import io.restassured.response.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AppointmentSteps {

    @LocalServerPort
    private int port;

    @Autowired
    private AppointmentRepository appointmentRepository;

    private Response response;

    @Before
    public void limparAgendamentos() {
        appointmentRepository.deleteAll();
    }

    @Dado("que o serviço {int} está cadastrado")
    public void servicoEstaCadastrado(int serviceId) {
        assertTrue(servicosCadastrados().contains(serviceId));
    }

    @Dado("que o serviço {int} não está cadastrado")
    public void servicoNaoEstaCadastrado(int serviceId) {
        assertFalse(servicosCadastrados().contains(serviceId));
    }

    @Dado("que existe um agendamento do serviço {int} em {string}")
    public void existeUmAgendamento(int serviceId, String startTime) {
        Response creationResponse = criarAgendamento(serviceId, startTime);
        assertEquals(201, creationResponse.statusCode());
    }

    @Dado("que existem dois agendamentos cadastrados")
    public void existemDoisAgendamentosCadastrados() {
        assertEquals(201, criarAgendamento(1, "2030-01-10T11:00:00").statusCode());
        assertEquals(201, criarAgendamento(2, "2030-01-10T12:00:00").statusCode());
    }

    @Quando("solicito o agendamento do serviço {int} em {string}")
    public void solicitoOAgendamento(int serviceId, String startTime) {
        response = criarAgendamento(serviceId, startTime);
    }

    @Quando("consulto a lista de agendamentos")
    public void consultoAListaDeAgendamentos() {
        response = given()
                .port(port)
                .when()
                .get("/appointments");
    }

    @Entao("a resposta deve ser {int} e o status do agendamento deve ser {string}")
    public void respostaComStatusDoAgendamento(int statusCode, String status) {
        assertEquals(statusCode, response.statusCode());
        assertEquals(status, response.jsonPath().getString("status"));
    }

    @Entao("a resposta deve ser {int} com o erro {string}")
    public void respostaComErro(int statusCode, String error) {
        assertEquals(statusCode, response.statusCode());
        assertEquals(error, response.jsonPath().getString("error"));
    }

    @Entao("a resposta deve ser {int} e conter {int} agendamentos")
    public void respostaComQuantidadeDeAgendamentos(int statusCode, int count) {
        assertEquals(statusCode, response.statusCode());
        assertEquals(count, response.jsonPath().getList("$").size());
    }

    private Response criarAgendamento(int serviceId, String startTime) {
        String requestBody = """
                {
                  "clientName": "Cliente BDD",
                  "clientContact": "31999999999",
                  "serviceId": %d,
                  "startTime": "%s"
                }
                """.formatted(serviceId, startTime);

        return given()
                .port(port)
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/appointments");
    }

    private List<Integer> servicosCadastrados() {
        Response catalogResponse = given()
                .port(port)
                .when()
                .get("/services");
        assertEquals(200, catalogResponse.statusCode());
        return catalogResponse.jsonPath().getList("id", Integer.class);
    }
}

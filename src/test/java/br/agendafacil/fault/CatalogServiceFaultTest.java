package br.agendafacil.fault;

import br.agendafacil.model.ServiceEntity;
import br.agendafacil.repository.ServiceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;

/**
 * FI-3 (opcional): falha e atraso ao consultar serviços (RF01).
 *
 * <p>O {@link ServiceRepository} é trocado por um mock. No primeiro cenário o
 * {@code findAll()} lança {@link DataAccessResourceFailureException} e a resposta
 * deve ser 503 SERVICO_INDISPONIVEL. No segundo, o {@code findAll()} demora 3
 * segundos para responder: a API não tem timeout, então a requisição espera o
 * banco inteiro, o que o teste evidencia medindo o tempo de resposta.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class CatalogServiceFaultTest {

    @MockitoBean
    ServiceRepository serviceRepository;

    @LocalServerPort
    int port;

    @Test
    void falhaAoConsultarServicosRetorna503() {
        when(serviceRepository.findAll())
                .thenThrow(new DataAccessResourceFailureException("banco indisponível"));

        given().port(port)
                .when().get("/services")
                .then().statusCode(503)
                .body("error", equalTo("SERVICO_INDISPONIVEL"))
                .body("message", notNullValue())
                .body("timestamp", notNullValue());
    }

    @Test
    void atrasoDe3SegundosAoConsultarServicosMostraFaltaDeTimeout() {
        doAnswer(invocation -> {
            Thread.sleep(3000);
            return List.of(
                    new ServiceEntity(1L, "Corte de cabelo", "Corte masculino ou feminino",
                            new BigDecimal("40.00"), 30),
                    new ServiceEntity(2L, "Barba", "Barba com toalha quente",
                            new BigDecimal("30.00"), 30),
                    new ServiceEntity(3L, "Corte + barba", "Pacote completo",
                            new BigDecimal("65.00"), 60)
            );
        }).when(serviceRepository).findAll();

        long elapsed = given().port(port)
                .when().get("/services")
                .then().statusCode(200)
                .body("$", hasSize(3))
                .extract().timeIn(TimeUnit.MILLISECONDS);

        System.out.println("FI-3: GET /services com atraso de 3 s no banco respondeu em " + elapsed + " ms");
        assertTrue(elapsed >= 3000,
                "Sem timeout, a API esperou o banco lento: resposta em " + elapsed + " ms");
    }
}

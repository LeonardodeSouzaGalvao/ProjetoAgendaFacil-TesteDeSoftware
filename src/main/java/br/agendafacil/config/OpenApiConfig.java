package br.agendafacil.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI agendaFacilOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("AgendaFácil API")
                        .version("1.0.0")
                        .description("""
                                API REST simplificada de agendamento de serviços, desenvolvida para o \
                                Trabalho Final de Teste de Software (BDD, Fault Injection e Desempenho).

                                Escopo: RF01 (consultar serviços), RF02 (realizar agendamento) e \
                                RF03 (consultar agendamentos), com as regras RN01, RN02, RN03, RN04 e RN07.

                                Todos os erros seguem o formato `{ "error", "message", "timestamp" }`."""))
                .servers(List.of(new Server().url("http://localhost:8080").description("Local")));
    }
}

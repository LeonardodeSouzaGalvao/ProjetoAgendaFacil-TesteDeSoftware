# AgendaFácil

API REST simplificada de agendamento de serviços, desenvolvida para o Trabalho Final de Teste de Software. O foco do trabalho é aplicar três técnicas de teste sobre a API: **BDD**, **Fault Injection** e **Teste de Desempenho**.

## Equipe

| Integrante | Responsabilidade |
| --- | --- |
| Leonardo | Base da API, RF02 (realizar agendamento), README |
| Caio | RF01 e RF03, tratamento de erros, conclusão |
| Gabriel | Desafio 1 – BDD |
| Pedro Henrique | Desafio 2 – Fault Injection |
| Henrique | Desafio 3 – Teste de Desempenho |

## Funcionalidades implementadas

| Código | Requisito |
| --- | --- |
| RF01 | Consultar serviços disponíveis (nome, descrição, preço e duração) |
| RF02 | Realizar agendamento (cliente, serviço, data e horário) |
| RF03 | Consultar os agendamentos cadastrados |

Regras de negócio adotadas: RN01, RN02, RN03, RN04 e RN07. Os detalhes, o contrato da API e as decisões tomadas estão em [`docs/requisitos-e-regras.md`](docs/requisitos-e-regras.md).

## Tecnologias

| Camada | Tecnologia |
| --- | --- |
| Linguagem e build | Java 21, Maven |
| Backend | Spring Boot 3.5 (Web, Data JPA, Validation) |
| Persistência | H2 (arquivo em `./data`; memória nos testes) |
| Documentação da API | springdoc-openapi (Swagger UI) |
| Testes | JUnit 5, RestAssured |
| BDD | Cucumber-JVM |
| Fault Injection | Mockito (`@MockitoBean`) |
| Desempenho | k6 |

## Estrutura do repositório

```
agendafacil/
├── src/main/java/br/agendafacil/      # código da API (controller, service, repository, model, dto, exception, config)
├── src/main/resources/                # application.yml
├── src/test/java/br/agendafacil/bdd/  # runner e steps do Cucumber
├── src/test/java/br/agendafacil/fault/# testes de Fault Injection
├── src/test/resources/features/       # cenários BDD (.feature)
├── perf/scripts/                      # scripts k6
├── perf/resultados/                   # saídas JSON do k6
├── evidencias/                        # prints e logs (api, bdd, fault, perf)
└── docs/                              # requisitos, análises de cada desafio e conclusão
```

## Pré-requisitos

- Java 21
- Maven 3.9+
- k6 (apenas para os testes de desempenho): https://grafana.com/docs/k6/latest/set-up/install-k6/

## Como executar a API

```bash
mvn spring-boot:run
```

- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- Console do H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/agendafacil`, usuário `sa`, sem senha)

## Como executar os testes


### Todos os testes (BDD + Fault Injection)

```bash
mvn test
```

### Apenas BDD

```bash
# TODO
```

### Apenas Fault Injection

```bash
# TODO
```

### Testes de desempenho

Com a API rodando e a pasta `data/` apagada antes de cada experimento:

```bash
# TODO
```

## Documentação dos desafios

- [Requisitos, regras e contrato da API](docs/requisitos-e-regras.md)
- [Desafio 1 – BDD](docs/bdd.md)
- [Desafio 2 – Fault Injection](docs/fault-injection.md)
- [Desafio 3 – Teste de Desempenho](docs/desempenho.md)
- [Conclusão](docs/conclusao.md)

## Vídeo

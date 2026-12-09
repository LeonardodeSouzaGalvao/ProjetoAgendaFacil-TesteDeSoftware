# AgendaFácil

API REST simplificada de agendamento de serviços, desenvolvida para o Trabalho Final de Teste de Software. Sobre ela foram aplicadas três técnicas de teste: **BDD**, **Fault Injection** e **Teste de Desempenho**.

O objetivo não é um sistema complexo, e sim avaliar como a aplicação se comporta em condições normais, diante de falhas e sob diferentes níveis de carga.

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
| RF03 | Consultar os agendamentos cadastrados (lista e por id) |

Cancelamento (RF04) e consulta de disponibilidade (RF05) ficaram fora do escopo. Os serviços são fixos e carregados automaticamente ao iniciar a aplicação.

### Regras de negócio

| Código | Regra | Resposta quando violada |
| --- | --- | --- |
| RN01 | Todo agendamento deve ter nome e contato do cliente | 400 `DADOS_INVALIDOS` |
| RN02 | Só serviços cadastrados podem ser agendados | 404 `SERVICO_NAO_ENCONTRADO` |
| RN03 | Não são permitidos agendamentos para datas passadas | 400 `DATA_PASSADA` |
| RN04 | Dois agendamentos não podem se sobrepor, considerando a duração do serviço | 409 `HORARIO_INDISPONIVEL` |
| RN07 | O agendamento só é salvo e confirmado depois que todas as validações passam | Nada é gravado se algo falhar |

RN05 e RN06 não se aplicam, pois dependem do cancelamento. O contrato completo e as decisões tomadas estão em [`docs/requisitos-e-regras.md`](docs/requisitos-e-regras.md).

### Endpoints

| Método | Rota | RF | Sucesso |
| --- | --- | --- | --- |
| GET | `/services` | RF01 | 200 + lista de serviços |
| POST | `/appointments` | RF02 | 201 + agendamento criado |
| GET | `/appointments` | RF03 | 200 + lista ordenada por `startTime` |
| GET | `/appointments/{id}` | RF03 | 200 + agendamento |

Todos os erros seguem o mesmo formato:

```json
{ "error": "HORARIO_INDISPONIVEL", "message": "O horário solicitado não está disponível.", "timestamp": "2026-12-08T15:00:00" }
```

Falhas de acesso ao banco retornam 503 `SERVICO_INDISPONIVEL`, e qualquer erro inesperado retorna 500 `ERRO_INTERNO`, sempre sem stack trace.

## Tecnologias

| Camada | Tecnologia |
| --- | --- |
| Linguagem e build | Java 21+, Maven |
| Backend | Spring Boot 3.5 (Web, Data JPA, Validation) |
| Persistência | H2 (arquivo em `./data`; memória nos testes) |
| Documentação da API | springdoc-openapi (Swagger UI) |
| Testes de API | JUnit 5, RestAssured |
| BDD | Cucumber-JVM 7 |
| Fault Injection | Mockito (`@MockitoBean`) |
| Desempenho | k6 |

## Estrutura do repositório

```
├── src/main/java/br/agendafacil/        # API: controller, service, repository, model, dto, exception, config
├── src/main/resources/                  # application.yml
├── src/test/java/br/agendafacil/api/    # testes de API (RF01, RF03 e formato de erro)
├── src/test/java/br/agendafacil/bdd/    # runner, configuração e steps do Cucumber
├── src/test/java/br/agendafacil/fault/  # testes de Fault Injection
├── src/test/resources/features/         # cenários BDD (.feature)
├── perf/scripts/                        # script k6 e script de execução dos experimentos
├── perf/resultados/                     # resultados JSON do k6
├── evidencias/                          # prints e logs de execução (api, bdd, fault, perf)
└── docs/                                # requisitos, análise de cada desafio e conclusão
```

## Pré-requisitos

- Java 21 ou superior
- Maven 3.9+
- k6, apenas para os testes de desempenho: https://grafana.com/docs/k6/latest/set-up/install-k6/

Para conferir a instalação:

```bash
java -version
mvn -version
k6 version
```

## Como executar a API

Na raiz do repositório:

```bash
mvn spring-boot:run
```

- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- Console do H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/agendafacil`, usuário `sa`, sem senha)

Os dados ficam salvos na pasta `data/`. Para começar com o banco vazio, pare a API e apague essa pasta.

### Exemplo de uso

Os pedidos podem ser feitos pelo Swagger ou pela linha de comando:

```bash
# RF01 – listar serviços
curl http://localhost:8080/services

# RF02 – realizar agendamento
curl -X POST http://localhost:8080/appointments \
  -H "Content-Type: application/json" \
  -d '{"clientName":"Ana Souza","clientContact":"31999999999","serviceId":1,"startTime":"2030-12-20T14:00:00"}'

# RF03 – listar agendamentos e consultar por id
curl http://localhost:8080/appointments
curl http://localhost:8080/appointments/1
```

Serviços disponíveis:

| id | Serviço | Preço | Duração |
| --- | --- | --- | --- |
| 1 | Corte de cabelo | R$ 40,00 | 30 min |
| 2 | Barba | R$ 30,00 | 30 min |
| 3 | Corte + barba | R$ 65,00 | 60 min |

## Como executar os testes

Os testes usam o perfil `test`, com banco H2 em memória. Não é preciso subir a API antes.

### Todos os testes (API, BDD e Fault Injection)

```bash
mvn test
```

O resultado esperado é `BUILD SUCCESS`, com 14 testes JUnit e os 5 cenários BDD aprovados.

> O Maven mostra `Tests run: 0` na linha do `RunCucumberTest`. É só uma limitação na contagem do Maven com o Cucumber: os 5 cenários são executados e aparecem no log e no relatório HTML.

### Apenas BDD (Desafio 1)

```bash
mvn test -Dtest=RunCucumberTest -DfailIfNoTests=false
```

O relatório HTML do Cucumber é gerado em `target/cucumber-report.html`.

### Apenas Fault Injection (Desafio 2)

```bash
# Linux, macOS ou Git Bash
mvn test -Dtest='*FaultTest'

# Windows PowerShell
mvn test "-Dtest=*FaultTest"
```

### Testes de desempenho (Desafio 3)

O script abaixo garante condições equivalentes nos dois experimentos. Ele apaga a pasta `data/`, sobe a API, roda o k6 e salva os resultados. Roda em Linux, macOS ou WSL:

```bash
mvn -DskipTests package
./perf/scripts/rodar-experimento.sh A 10   # Experimento A: 10 usuários, 1 min
./perf/scripts/rodar-experimento.sh B 30   # Experimento B: 30 usuários, 1 min
```

Para rodar manualmente (inclusive no Windows), apague a pasta `data/` e suba a API com `mvn spring-boot:run`. Depois, em outro terminal:

```bash
k6 run -e VUS=10 --summary-trend-stats "avg,p(95)" --summary-export perf/resultados/experimento-A.json perf/scripts/experimento.js
```

Para o Experimento B, repita o processo com `VUS=30` e `experimento-B.json`.

## Resultados

### Desafio 1 – BDD

5 cenários automatizados, todos aprovados. Os cenários cobrem um agendamento com sucesso, um serviço inexistente (falha), a sobreposição de horários (RN04), uma data passada (RN03) e a consulta de agendamentos (RF03).

Detalhes em [`docs/bdd.md`](docs/bdd.md).

### Desafio 2 – Fault Injection

| Cenário | Ponto de injeção | Resultado |
| --- | --- | --- |
| FI-1 | Falha no `save()` do agendamento | 503 no formato padrão; nada gravado no banco |
| FI-2 | Falha na verificação de conflito (RN04) | 503; `save()` nunca chamado; banco inalterado (RN07) |
| FI-3 | Falha e atraso de 3 s ao consultar serviços | 503 na falha; com atraso, resposta em cerca de 3 s, o que mostra a falta de timeout |

Análise e melhorias em [`docs/fault-injection.md`](docs/fault-injection.md).

### Desafio 3 – Teste de Desempenho

Endpoint `GET /appointments`, com 50 agendamentos cadastrados:

| Métrica | A (10 usuários) | B (30 usuários) |
| --- | --- | --- |
| Tempo médio de resposta | 6,93 ms | 23,65 ms |
| p95 | 19,32 ms | 56,05 ms |
| Requisições por segundo | 1.288,7 | 1.178,9 |
| Taxa de erros | 0,00% | 0,00% |

Com 3 vezes mais usuários, o tempo de resposta cresceu cerca de 3 vezes e a vazão caiu 8,5%, sem erros. A comparação completa, as limitações e as propostas de melhoria estão em [`docs/desempenho.md`](docs/desempenho.md).

## Documentação

- [Requisitos, regras e contrato da API](docs/requisitos-e-regras.md)
- [Desafio 1 – BDD](docs/bdd.md)
- [Desafio 2 – Fault Injection](docs/fault-injection.md)
- [Desafio 3 – Teste de Desempenho](docs/desempenho.md)
- [Conclusão](docs/conclusao.md)

## Evidências

| Pasta | Conteúdo |
| --- | --- |
| [`evidencias/api/`](evidencias/api/) | Chamadas reais à API |
| [`evidencias/bdd/`](evidencias/bdd/) | Log do `mvn test`, prints e relatório HTML do Cucumber |
| [`evidencias/fault/`](evidencias/fault/) | Log da execução dos testes de falha |
| [`evidencias/perf/`](evidencias/perf/) | Saída do k6 nos experimentos A e B |

## Vídeo

Link do vídeo: _a definir_

## Licença

Distribuído sob a licença MIT. Veja [`LICENSE`](LICENSE).

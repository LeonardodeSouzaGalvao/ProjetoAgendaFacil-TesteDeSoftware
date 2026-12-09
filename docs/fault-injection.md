# Desafio 2 – Fault Injection

## Ferramentas

Mockito (`@MockitoBean`) com Spring Boot Test e RestAssured. A consistência do banco é verificada com `JdbcTemplate`, que lê o banco sem passar pelo mock. Testes em `src/test/java/br/agendafacil/fault/`.

## Cenários

### FI-1 – Falha ao salvar o agendamento

1. **Funcionalidade e ponto de processamento:** RF02 – `AppointmentRepository.save()`
2. **Falha introduzida:** `DataAccessResourceFailureException` (banco indisponível na gravação)
3. **Comportamento esperado:** 503 `SERVICO_INDISPONIVEL` em JSON, sem stack trace; nenhum agendamento gravado
4. **Teste automatizado:** `AppointmentSaveFaultTest.falhaAoSalvarNaoDeixaAgendamentoNoBanco`
5. **Resposta e consistência observadas:** a API respondeu 503 com `{"error": "SERVICO_INDISPONIVEL", "message": "Serviço temporariamente indisponível. Tente novamente mais tarde.", "timestamp": "..."}`, sem stack trace. A contagem de linhas da tabela `appointment` via `JdbcTemplate` ficou igual antes e depois da requisição (0 → 0): pela RN07 e pelo `@Transactional`, nada foi gravado.
6. **Análise e melhorias:** a falha foi contida no formato único de erro e não deixou dado parcial no banco, então o comportamento está correto. O que pode melhorar: (a) **retry** – uma falha transitória de gravação poderia ser repetida algumas vezes antes de desistir; (b) **circuit breaker** – se o banco caiu, falhar rápido em vez de tentar a gravação a cada requisição; (c) **mensagem** – o 503 genérico não distingue "banco fora" de outra falha de acesso, o que dificulta o diagnóstico por quem consome a API (o log interno registra a causa, então a informação não se perde para o operador).

### FI-2 – Falha na validação de conflito (RN07)

1. **Funcionalidade e ponto de processamento:** RF02 – `AppointmentRepository.existsConflict()`
2. **Falha introduzida:** exceção durante a verificação de conflito de horário
3. **Comportamento esperado:** 503; `save()` nunca é chamado; banco inalterado
4. **Teste automatizado:** `AppointmentConflictFaultTest.falhaNaValidacaoDeConflitoNaoSalvaNemAlteraOBanco`
5. **Resposta e consistência observadas:** a API respondeu 503 `SERVICO_INDISPONIVEL` no formato único de erro. O Mockito confirmou que `save()` nunca foi chamado (`verify(repo, never()).save(any())`) e a contagem de linhas via `JdbcTemplate` ficou inalterada: a ordem das validações (RN01 → RN02 → RN03 → RN04 → save) impediu a gravação sem a RN04 confirmada.
6. **Análise e melhorias:** o ponto crítico deste cenário é a ordem das validações. Se o `save()` viesse antes da checagem de conflito, uma falha na RN04 deixaria um agendamento sem garantia de horário livre. A implementação atual evita isso. Melhorias: (a) **retry** na consulta de conflito, por ser uma leitura (idempotente) e portanto segura de repetir; (b) **circuit breaker** igual ao FI-1; (c) registrar em log qual validação falhou, para distinguir falha de banco na leitura da falha na gravação.

### FI-3 (opcional) – Atraso ou falha ao consultar serviços

1. **Funcionalidade e ponto de processamento:** RF01 – `ServiceRepository.findAll()`
2. **Falha introduzida:** exceção (`DataAccessResourceFailureException`) e, num segundo teste, atraso de 3 s (`doAnswer` com `Thread.sleep`)
3. **Comportamento esperado:** com exceção, 503 `SERVICO_INDISPONIVEL` no JSON padrão; com atraso, a requisição espera o banco (não há timeout) e o tempo de resposta é medido no teste
4. **Teste automatizado:** `CatalogServiceFaultTest.falhaAoConsultarServicosRetorna503` e `CatalogServiceFaultTest.atrasoDe3SegundosAoConsultarServicosMostraFaltaDeTimeout`
5. **Resposta e consistência observadas:** com a exceção, a API respondeu 503 `SERVICO_INDISPONIVEL` no formato único. Com o atraso de 3 s, a API respondeu 200 com os 3 serviços, mas em **3059 ms**: sem timeout, a requisição ficou esperando o banco lento o tempo todo (log em `evidencias/fault/mvn-test-fault.txt`). Como é uma consulta, não há escrita no banco a verificar.
6. **Análise e melhorias:** o tratamento da exceção está correto, mas o cenário de atraso expõe a **falta de timeout**: um banco lento trava as threads da API e pode derrubar o serviço inteiro sob carga (o que o Desafio 3 de desempenho mede). Melhorias: (a) **timeout** nas consultas ao banco (ex.: `spring.datasource.hikari.connection-timeout` e timeout de transação com `@Transactional(timeout = ...)`), falhando rápido com 503 em vez de esperar; (b) **circuit breaker**, para parar de chamar um banco degradado; (c) **cache** do catálogo de serviços, que é fixo (seed), reduzindo a dependência do banco no RF01.

## Como executar

```bash
mvn test                                          # toda a suíte (perfil test, H2 em memória)
mvn -Dtest='*FaultTest' test                      # só os testes de injeção de falha
```

## Evidências

- `evidencias/fault/mvn-test-fault.txt` – log real do `mvn test` com os 4 testes de falha passando (14 testes no total, 0 falhas), incluindo os erros 503 tratados pelo `GlobalExceptionHandler` e o tempo medido de 3059 ms no cenário de atraso do FI-3.

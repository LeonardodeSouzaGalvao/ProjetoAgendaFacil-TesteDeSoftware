# Desafio 2 – Fault Injection

Responsável: Pedro Henrique.

## Ferramentas

Mockito (`@MockitoBean`) com Spring Boot Test e RestAssured. A consistência do banco é verificada com `JdbcTemplate`, que lê o banco sem passar pelo mock. Testes em `src/test/java/br/agendafacil/fault/`.

## Cenários

### FI-1 – Falha ao salvar o agendamento

1. **Funcionalidade e ponto de processamento:** RF02 – `AppointmentRepository.save()`
2. **Falha introduzida:** `DataAccessResourceFailureException` (banco indisponível na gravação)
3. **Comportamento esperado:** 503 `SERVICO_INDISPONIVEL` em JSON, sem stack trace; nenhum agendamento gravado
4. **Teste automatizado:** <!-- nome da classe/método -->
5. **Resposta e consistência observadas:** <!-- preencher -->
6. **Análise e melhorias:** <!-- preencher -->

### FI-2 – Falha na validação de conflito (RN07)

1. **Funcionalidade e ponto de processamento:** RF02 – `AppointmentRepository.existsConflict()`
2. **Falha introduzida:** exceção durante a verificação de conflito de horário
3. **Comportamento esperado:** 503; `save()` nunca é chamado; banco inalterado
4. **Teste automatizado:** <!-- nome da classe/método -->
5. **Resposta e consistência observadas:** <!-- preencher -->
6. **Análise e melhorias:** <!-- preencher -->

### FI-3 (opcional) – Atraso ou falha ao consultar serviços

1. **Funcionalidade e ponto de processamento:** RF01 – `ServiceRepository.findAll()`
2. **Falha introduzida:** atraso de 3 s ou exceção
3. **Comportamento esperado:** <!-- preencher -->
4. **Teste automatizado:** <!-- preencher -->
5. **Resposta e consistência observadas:** <!-- preencher -->
6. **Análise e melhorias:** <!-- preencher -->

## Como executar

```bash
# TODO
```

## Evidências

<!-- prints e logs em evidencias/fault/ -->

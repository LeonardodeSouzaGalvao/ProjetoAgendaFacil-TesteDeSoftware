# Desafio 1 – BDD

Responsável: Gabriel.

## Ferramentas

Cucumber-JVM + JUnit 5 + RestAssured. As features em português (`# language: pt`) ficam em `src/test/resources/features/`, e o runner, a configuração Spring e os steps ficam em `src/test/java/br/agendafacil/bdd/`.

## Cenários definidos

### Sucesso — agendar serviço disponível (RF02, RN07)

```gherkin
Dado que o serviço 1 está cadastrado
Quando solicito o agendamento do serviço 1 em "2030-01-10T09:00:00"
Então a resposta deve ser 201 e o status do agendamento deve ser "CONFIRMADO"
```

### Falha — serviço inexistente (RF02, RN02)

```gherkin
Dado que o serviço 99 não está cadastrado
Quando solicito o agendamento do serviço 99 em "2030-01-10T09:00:00"
Então a resposta deve ser 404 com o erro "SERVICO_NAO_ENCONTRADO"
```

### Regra de negócio — sobreposição de horários (RF02, RN04)

O serviço 3 dura 60 minutos; portanto, um novo agendamento do serviço 1 às 10h30 deve ser recusado.

```gherkin
Dado que o serviço 3 está cadastrado
E que existe um agendamento do serviço 3 em "2030-01-10T10:00:00"
Quando solicito o agendamento do serviço 1 em "2030-01-10T10:30:00"
Então a resposta deve ser 409 com o erro "HORARIO_INDISPONIVEL"
```

### Regra de negócio — data passada (RF02, RN03)

```gherkin
Dado que o serviço 1 está cadastrado
Quando solicito o agendamento do serviço 1 em "2000-01-01T10:00:00"
Então a resposta deve ser 400 com o erro "DATA_PASSADA"
```

### Sucesso — consultar agendamentos (RF03)

```gherkin
Dado que existem dois agendamentos cadastrados
Quando consulto a lista de agendamentos
Então a resposta deve ser 200 e conter 2 agendamentos
```

Um hook `@Before` limpa os agendamentos com `AppointmentRepository.deleteAll()` antes de cada cenário. As datas usam anos distantes ou datas passadas fixas para não depender do dia em que os testes forem executados.

## Como executar

```powershell
mvn test
```

O runner gera o relatório HTML em `target/cucumber-report.html`.

## Evidências

- Saída real da execução: `evidencias/bdd/mvn-test.txt`.
- Resultado do build: `evidencias/bdd/bdd-build-sucesso.png`.
- Resumo dos cenários aprovados: `evidencias/bdd/bdd-resumo-cenarios-aprovados.png`.
- Cenários e passos aprovados: `evidencias/bdd/bdd-cenarios-e-passos-aprovados.png`.
- Relatório HTML do Cucumber: `evidencias/bdd/cucumber-report.html` (gerado em `target/cucumber-report.html` por `mvn test`).

## Resultados

Execução de `mvn test`: `BUILD SUCCESS`. Os 10 testes JUnit e os 5 cenários BDD foram executados sem falhas, erros ou itens ignorados.


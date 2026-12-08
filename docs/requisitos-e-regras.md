# Requisitos, regras de negócio e contrato da API

Responsável: Caio. Qualquer mudança neste arquivo deve ser avisada ao grupo antes de ir para o código.

## Escopo

| Código | Requisito |
| --- | --- |
| RF01 | Consultar serviços disponíveis, com nome, descrição, preço e duração |
| RF02 | Realizar agendamento, informando dados do cliente, serviço, data e horário |
| RF03 | Consultar os agendamentos cadastrados (lista e por id) |

Fora do escopo: RF04 (cancelar) e RF05 (consultar disponibilidade). Os serviços são fixos e carregados por seed ao iniciar a aplicação.

## Regras de negócio

| Código | Regra | Onde é verificada | Resposta |
| --- | --- | --- | --- |
| RN01 | Todo agendamento deve ter nome e contato do cliente, não vazios | Bean Validation no DTO (`@NotBlank`) | 400 `DADOS_INVALIDOS` |
| RN02 | Só serviços cadastrados podem ser agendados | `ServiceRepository.findById` | 404 `SERVICO_NAO_ENCONTRADO` |
| RN03 | Não se agenda para data e hora passadas | Comparação com `LocalDateTime.now()` | 400 `DATA_PASSADA` |
| RN04 | Dois agendamentos não podem se sobrepor, considerando a duração do serviço | `AppointmentRepository.existsConflict` | 409 `HORARIO_INDISPONIVEL` |
| RN07 | O agendamento só é salvo e confirmado depois que RN01 a RN04 passam; se algo falhar no meio, nada é salvo | Ordem das validações + `@Transactional` | Status `CONFIRMADO` só no sucesso |

Sobreposição (RN04): o novo agendamento conflita se `novoInicio < fimExistente` e `inicioExistente < novoFim`. O fim é o início + a duração do serviço e fica salvo no agendamento.

Como não há cancelamento, todo agendamento salvo tem status `CONFIRMADO`. RN05 e RN06 não se aplicam.

## Contrato da API

Base: `http://localhost:8080`. JSON com campos em camelCase.

| Método | Rota | RF | Sucesso | Erros |
| --- | --- | --- | --- | --- |
| GET | `/services` | RF01 | 200 + lista de serviços | 503 |
| POST | `/appointments` | RF02 | 201 + agendamento criado | 400 · 404 · 409 · 503 |
| GET | `/appointments` | RF03 | 200 + lista ordenada por `startTime` | 503 |
| GET | `/appointments/{id}` | RF03 | 200 + agendamento | 404 · 503 |

### Serviço

```json
{ "id": 1, "name": "Corte de cabelo", "description": "Corte masculino ou feminino", "price": 40.00, "durationMinutes": 30 }
```

### Corpo de POST /appointments

```json
{ "clientName": "Ana Souza", "clientContact": "31999999999", "serviceId": 1, "startTime": "2026-12-20T14:00:00" }
```

### Agendamento (resposta)

```json
{
  "id": 1,
  "clientName": "Ana Souza",
  "clientContact": "31999999999",
  "serviceId": 1,
  "serviceName": "Corte de cabelo",
  "startTime": "2026-12-20T14:00:00",
  "endTime": "2026-12-20T14:30:00",
  "status": "CONFIRMADO"
}
```

### Erro (formato único)

```json
{ "error": "HORARIO_INDISPONIVEL", "message": "O horário solicitado não está disponível.", "timestamp": "2026-12-08T15:00:00" }
```

| HTTP | `error` | Quando |
| --- | --- | --- |
| 400 | `DADOS_INVALIDOS` | Nome ou contato vazio, campo obrigatório faltando (RN01) |
| 400 | `DATA_PASSADA` | `startTime` antes de agora (RN03) |
| 404 | `SERVICO_NAO_ENCONTRADO` | `serviceId` não existe (RN02) |
| 404 | `AGENDAMENTO_NAO_ENCONTRADO` | `id` não existe |
| 409 | `HORARIO_INDISPONIVEL` | Sobreposição com agendamento existente (RN04) |
| 503 | `SERVICO_INDISPONIVEL` | Falha de acesso ao banco (`DataAccessException`) |
| 500 | `ERRO_INTERNO` | Qualquer outra exceção não prevista |

### Seed de serviços (ids fixos)

| id | Nome | Descrição | Preço (R$) | Duração (min) |
| --- | --- | --- | --- | --- |
| 1 | Corte de cabelo | Corte masculino ou feminino | 40,00 | 30 |
| 2 | Barba | Barba com toalha quente | 30,00 | 30 |
| 3 | Corte + barba | Pacote completo | 65,00 | 60 |

## Arquitetura

Fluxo: `Controller` → `Service` → `Repository` → H2.

- Controller nunca chama repositório; só chama o Service.
- Service só acessa o banco pelos métodos de repositório abaixo (são os pontos de injeção de falhas).
- `AppointmentService.create` é `@Transactional` e valida na ordem RN01 → RN02 → RN03 → RN04 → `save` (RN07).
- `GlobalExceptionHandler` converte as exceções no formato de erro acima, sem stack trace.

```java
public interface ServiceRepository extends JpaRepository<ServiceEntity, Long> {
    // findAll() e findById() herdados
}

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    @Query("select case when count(a) > 0 then true else false end from Appointment a where a.startTime < :end and a.endTime > :start")
    boolean existsConflict(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    // save(), findAll(Sort) e findById() herdados
}
```

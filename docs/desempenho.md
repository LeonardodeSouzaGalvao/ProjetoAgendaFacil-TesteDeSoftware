# Desafio 3 – Teste de Desempenho

Responsável: Henrique.

## Configuração dos experimentos

- **Ferramenta:** k6
- **Endpoint:** `GET /appointments`
- **Massa de dados:** 50 agendamentos criados no `setup()` do script
- **Ambiente:**
- **Condições equivalentes:** pasta `data/` apagada e API reiniciada antes de cada experimento; mesma máquina; outros programas fechados

| Experimento | Usuários virtuais | Duração |
| --- | --- | --- |
| A | 10 | 1 min |
| B | 30 | 1 min |

## Como executar

```bash
```

## Resultados

| Métrica | Experimento A (10 VUs) | Experimento B (30 VUs) | Variação |
| --- | --- | --- | --- |
| Tempo médio de resposta (ms) | | | |
| p95 (ms) | | | |
| Requisições por segundo | | | |
| Taxa de erros (%) | | | |

Saídas completas em `perf/resultados/` e prints em `evidencias/perf/`.

## Comparação e análise

## Propostas de melhoria


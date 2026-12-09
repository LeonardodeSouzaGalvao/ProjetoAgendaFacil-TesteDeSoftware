# Desafio 3 – Teste de Desempenho

## Configuração dos experimentos

- **Ferramenta:** k6 v2.4.0
- **Endpoint:** `GET /appointments` (RF03), que lista todos os agendamentos ordenados por `startTime`
- **Massa de dados:** 50 agendamentos criados no `setup()` do script (serviço 1, 10 por dia entre 08h e 17h, de 02/01/2030 a 06/01/2030, sem sobreposição)
- **Script:** [`perf/scripts/experimento.js`](../perf/scripts/experimento.js), o mesmo nos dois experimentos; só muda o número de usuários virtuais (variável `VUS`)
- **Carga:** cada usuário virtual repete `GET /appointments` sem pausa entre as requisições, durante 1 minuto. Cada iteração confere se o status é 200 e se a lista tem os 50 agendamentos
- **Ambiente:** GitHub Codespace com 2 vCPU (AMD EPYC), 7,8 GB de RAM, Linux 6.8, OpenJDK 25, API rodando pelo jar (`java -jar target/agendafacil-1.0.0.jar`), H2 em arquivo. O k6 rodou na mesma máquina que a API
- **Condições equivalentes:** antes de cada experimento a pasta `data/` foi apagada e a API reiniciada, com 5 s de espera depois de subir. Mesma máquina, sem outros programas rodando. O script [`perf/scripts/rodar-experimento.sh`](../perf/scripts/rodar-experimento.sh) faz esses passos sempre na mesma ordem
- **Data da execução:** 08/12/2026, às 21h28 (horário de Brasília), depois do marco M2

| Experimento | Usuários virtuais | Duração |
| --- | --- | --- |
| A | 10 | 1 min |
| B | 30 | 1 min |

## Como executar

Pré-requisitos: Java 21+, Maven e k6 instalados. Na raiz do repositório:

```bash
# gera o jar da API (uma vez)
mvn -DskipTests package

# Experimento A: apaga data/, sobe a API, roda o k6 com 10 VUs e para a API
./perf/scripts/rodar-experimento.sh A 10

# Experimento B: mesmo processo com 30 VUs
./perf/scripts/rodar-experimento.sh B 30
```

Para rodar só o k6 contra uma API que já está no ar (com a pasta `data/` limpa):

```bash
k6 run -e VUS=10 --summary-trend-stats "avg,p(95)" \
  --summary-export perf/resultados/experimento-A.json perf/scripts/experimento.js
```

## Resultados

| Métrica | Experimento A (10 VUs) | Experimento B (30 VUs) | Variação |
| --- | --- | --- | --- |
| Tempo médio de resposta (`http_req_duration` avg) | 6,93 ms | 23,65 ms | +241% (3,4×) |
| p95 (`http_req_duration` p(95)) | 19,32 ms | 56,05 ms | +190% (2,9×) |
| Mediana | 4,81 ms | 19,18 ms | +299% (4,0×) |
| Tempo máximo | 262 ms | 446 ms | +70% |
| Requisições por segundo (`http_reqs` rate) | 1.288,7 | 1.178,9 | −8,5% |
| Total de requisições em 1 min | 78.382 | 71.457 | −8,8% |
| Taxa de erros (`http_req_failed`) | 0,00% | 0,00% | sem mudança |
| Checks aprovados | 100% | 100% | sem mudança |

O total de requisições inclui as 51 do `setup()` (1 `GET /services` e 50 `POST /appointments`). Os dois experimentos passaram nos limites de referência do script (p95 < 500 ms e erros < 1%).

Saídas completas em `perf/resultados/experimento-A.json` e `perf/resultados/experimento-B.json`. As saídas do terminal estão em `evidencias/perf/experimento-A-saida-k6.txt` e `evidencias/perf/experimento-B-saida-k6.txt`.

## Comparação e análise

**O tempo de resposta subiu bem mais que a carga.** Com 3 vezes mais usuários, o tempo médio ficou 3,4 vezes maior e o p95 quase 3 vezes maior. A vazão não acompanhou: caiu 8,5%, de cerca de 1.289 para 1.179 requisições por segundo.

**A API já estava no limite com 10 usuários.** Como os usuários virtuais não fazem pausa, cada um dispara a próxima requisição assim que recebe a resposta. Com 10 usuários a API já atendia cerca de 1.290 req/s e as 2 vCPUs ficaram ocupadas. Os 20 usuários a mais do Experimento B não conseguiram ser atendidos mais rápido; passaram a esperar na fila: pela CPU e pelo pool de conexões com o banco, que tem 10 conexões por padrão no HikariCP (30 usuários disputam 10 conexões). A conta bate com a Lei de Little: 30 usuários ÷ 0,0237 s ≈ 1.268 req/s, próximo do valor medido. Ou seja, o aumento do tempo de resposta veio quase todo da espera na fila, não de processamento mais lento.

**A queda de vazão vem da disputa por CPU.** Com 30 usuários há mais threads concorrendo pelas mesmas 2 vCPUs. O próprio k6 também roda na mesma máquina e gasta mais CPU com mais usuários. Isso explica parte da queda de 8,5%.

**Não houve erros.** Nenhuma requisição falhou e todas as respostas trouxeram os 50 agendamentos. Nessa faixa de carga a API degrada só em tempo de resposta, não em disponibilidade. Mesmo no pior caso, o p95 de 56 ms ficou muito abaixo do limite de 500 ms.

**Cada resposta é grande.** Cada `GET /appointments` devolve os 50 agendamentos, cerca de 10 KB. Foram cerca de 13 MB/s de dados recebidos. Como a rota não tem paginação, o custo de cada requisição cresce junto com o número de agendamentos cadastrados.

## Limitações

- O k6 e a API rodaram na mesma máquina de 2 vCPUs e disputaram CPU. Os números absolutos valem para este ambiente e não representam um servidor de produção; a comparação A × B continua válida porque as condições foram as mesmas.
- Sem pausa entre requisições, o teste mede a API saturada. Usuários reais fazem pausas, então 30 usuários reais geram bem menos carga que 30 VUs.
- Só a leitura (`GET /appointments`) foi medida. Escritas concorrentes em `POST /appointments` não foram testadas e podem ter outro comportamento, por causa da verificação de conflito (RN04) e das transações.
- A base tinha só 50 agendamentos. Com milhares, a consulta sem paginação e sem índice ficaria mais lenta.
- Cada experimento rodou uma vez, por 1 minuto, sem aquecimento da JVM além dos 5 s de espera e das requisições do `setup()`. Repetições ajudariam a medir a variação entre execuções.
- O H2 é um banco embarcado e não reproduz o comportamento de um banco de produção, como PostgreSQL, sob concorrência.

## Propostas de melhoria

- **Paginação em `GET /appointments`** (`?page=&size=`), para limitar o tamanho da resposta e o trabalho de cada requisição quando a base crescer.
- **Índice em `startTime`** na tabela `appointment`. Ele ajuda a ordenação da listagem e a consulta de conflito `existsConflict` (RN04), que filtra por `startTime` e `endTime`.
- **Cache em `GET /services`**: os serviços são fixos (seed), então a lista pode ficar em memória (`@Cacheable`) sem ir ao banco a cada requisição.
- **Ajuste do pool de conexões (HikariCP) e das threads do Tomcat** de acordo com o número de CPUs, e medir de novo para achar o melhor tamanho.
- **Ambiente de teste mais próximo do real:** k6 em outra máquina, banco PostgreSQL, cenário com pausa entre requisições (`sleep`) e fases de subida de carga (`stages`) para achar o ponto em que a API começa a dar erro.

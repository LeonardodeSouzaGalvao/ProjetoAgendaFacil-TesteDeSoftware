# Conclusão

Responsável: Caio. Consolida os tópicos enviados por cada integrante (um aprendizado, uma limitação e uma melhoria por parte do trabalho).

> **Status:** rascunho. As seções marcadas com `TODO` aguardam os tópicos de cada integrante (prazo: fim da Etapa 3) e os números finais de BDD, Fault Injection e desempenho.

## Resumo do que foi feito

O AgendaFácil foi implementado como uma API REST em Java 21 com Spring Boot e H2, cobrindo RF01 (consultar serviços), RF02 (realizar agendamento) e RF03 (consultar agendamentos), com as regras RN01, RN02, RN03, RN04 e RN07. Sobre essa API foram aplicadas três técnicas de teste:

| Desafio | Técnica | Resultado |
| --- | --- | --- |
| 1 | BDD com Cucumber (cenários em português) | TODO: nº de cenários e resultado — ver [bdd.md](bdd.md) |
| 2 | Fault Injection com Mockito nos repositórios | TODO: cenários FI executados e resultado — ver [fault-injection.md](fault-injection.md) |
| 3 | Desempenho com k6 (10 × 30 usuários) | TODO: principais métricas A × B — ver [desempenho.md](desempenho.md) |

## Principais aprendizados

- **API (RF01, RF03 e tratamento de erros — Caio):** definir o contrato da API e o formato único de erro antes de codar permitiu que BDD, Fault Injection e desempenho fossem escritos em paralelo à implementação. Centralizar o tratamento de exceções em um `@RestControllerAdvice` fez com que falhas de banco (`DataAccessException`) virassem sempre 503 em JSON, que é exatamente o que os testes de injeção de falhas verificam.
- **API (base e RF02 — Leonardo):** TODO
- **BDD (Gabriel):** TODO
- **Fault Injection (Pedro Henrique):** TODO
- **Desempenho (Henrique):** TODO

## Limitações identificadas

- **API (Caio):** `GET /appointments` devolve todos os agendamentos de uma vez, sem paginação nem filtro por data; com o crescimento da base, o tempo de resposta e o tamanho do JSON crescem linearmente. Além disso, o H2 em arquivo não é um banco adequado para produção nem para acesso concorrente intenso.
- **API (Leonardo):** TODO
- **BDD (Gabriel):** TODO
- **Fault Injection (Pedro Henrique):** TODO
- **Desempenho (Henrique):** TODO

## Melhorias propostas

- **API (Caio):** paginação e filtro por período em `GET /appointments`, índice em `startTime`, cache do catálogo em `GET /services` (os serviços são fixos) e testes de contrato automatizados para garantir que todo erro siga o formato `{ error, message, timestamp }`.
- **API (Leonardo):** TODO
- **BDD (Gabriel):** TODO
- **Fault Injection (Pedro Henrique):** TODO
- **Desempenho (Henrique):** TODO

## Considerações finais

TODO: fechar com 1 ou 2 parágrafos ligando os resultados dos três desafios — o que os testes mostraram sobre o comportamento da API em condições normais, sob falhas e sob carga, e o que a equipe faria de diferente.

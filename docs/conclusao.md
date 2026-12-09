# Conclusão

Implementamos a API do AgendaFácil em Spring Boot, utilizando banco de dados em memória H2. Ela permite consultar os serviços oferecidos, fazer um agendamento e consultar os agendamentos feitos (RF01, RF02 e RF03). Ao agendar, a API exige nome e contato do cliente (RN01), só aceita serviços cadastrados (RN02), recusa datas que já passaram (RN03) e não deixa dois agendamentos se sobreporem, considerando a duração de cada serviço (RN04). O agendamento só é salvo e confirmado depois que todas essas validações passam (RN07). Em cima dela aplicamos os três desafios. Os resultados detalhados estão em [bdd.md](bdd.md), [fault-injection.md](fault-injection.md) e [desempenho.md](desempenho.md). Em resumo:

| Desafio | Resultado |
| --- | --- |
| BDD | 5 cenários em Cucumber, todos passando: agendamento com sucesso, serviço inexistente, horário que se sobrepõe a outro, data passada e listagem dos agendamentos |
| Fault Injection | 3 cenários: falha do banco ao salvar o agendamento, falha do banco ao verificar conflito de horário e falha ou lentidão ao consultar os serviços. Nas falhas a API respondeu 503 e não gravou nada pela metade |
| Desempenho | De 10 para 30 usuários, o tempo médio subiu de 6,9 ms para 23,7 ms e o p95 de 19,3 ms para 56,0 ms, sem nenhum erro |

Rodando `mvn test`, passam os 14 testes JUnit (API e Fault Injection) e os 5 cenários do Cucumber.

## Principais aprendizados

O que mais ajudou foi fechar o contrato da API logo no começo: rotas, formato do JSON e a tabela de erros. Com isso, o pessoal do BDD, do Fault Injection e do desempenho conseguiu começar antes de a API estar pronta. Os cenários BDD, por exemplo, foram escritos a partir do contrato enquanto a consulta de agendamentos ainda estava sendo feita.

Com o Fault Injection, entendemos melhor por que a ordem das validações no `AppointmentService.create` importa. Quando forçamos uma falha do banco bem na hora de verificar se o horário estava livre, o `save()` não chegou a ser chamado. Se a gravação viesse antes, ficaria salvo um agendamento sem a garantia de que o horário não se sobrepunha a outro. Também vimos que só lançar a exceção não prova nada. O que mostrou que o banco ficou consistente foi contar as linhas com o `JdbcTemplate`, por fora do mock.

Ter um único `GlobalExceptionHandler` também valeu a pena. Qualquer falha de banco cai no mesmo 503 com o mesmo JSON, então os testes de falha só precisaram conferir isso.

No teste de desempenho, o resultado contrariou o que a gente esperava. Com 30 usuários a API não atendeu mais requisições do que com 10; atendeu até um pouco menos (de 1.289 para 1.179 req/s). Ela já estava no limite com 10 usuários, e quem chegou depois ficou esperando na fila, tanto pela CPU quanto pelas 10 conexões do pool do banco.

## Limitações identificadas

- O `GET /appointments` devolve tudo de uma vez, sem paginação. Com 50 agendamentos, cada resposta já tinha uns 10 KB, e isso só cresce com o uso.
- Não existe proteção contra dois agendamentos simultâneos para o mesmo horário. O `existsConflict` e o `save` são chamados separados, então duas requisições ao mesmo tempo podem passar pela checagem antes de qualquer uma gravar. Nenhum teste cobre esse caso.
- Não há timeout no acesso ao banco. No teste em que simulamos um banco lento na consulta de serviços, com 3 s de atraso, a requisição esperou os 3 s inteiros (3059 ms). Com carga, isso pode travar as threads da API.
- As falhas do Fault Injection foram simuladas com mock. Não chegamos a derrubar o banco de verdade.
- O teste de desempenho rodou o k6 e a API na mesma máquina (2 vCPUs), uma vez só por experimento e só com leitura. Os números servem para comparar A com B, mas não representam um servidor de verdade.
- No BDD, a consulta de serviços só aparece nos passos "Dado", para conferir se o serviço existe. Não há cenário que teste essa consulta em si, nem o caso de agendar sem nome ou sem contato do cliente. Além disso, o relatório do Surefire mostra o runner do Cucumber com 0 testes, e os cenários só aparecem na saída do Cucumber.
- Usamos H2, que não é o banco que se usaria em produção.

## Melhorias propostas

A primeira coisa a fazer seria colocar timeout nas consultas ao banco e paginação no `GET /appointments`. As duas mudanças são pequenas e resolvem boa parte do que apareceu no Fault Injection e no teste de desempenho. Na mesma linha, daria para adicionar um índice em `startTime` (usado na listagem e na checagem de conflito) e deixar a lista de serviços em cache, já que ela nunca muda.

Para impedir de vez dois agendamentos no mesmo horário, o ideal seria travar a consulta de conflito ou criar uma restrição no banco, junto com um teste que mande duas requisições para o mesmo horário ao mesmo tempo. Retry nas leituras e um circuit breaker também ajudariam quando o banco ficar instável.

Nos testes, faltou um cenário BDD para a consulta de serviços e outro para o agendamento sem nome ou contato do cliente. Um *Esquema do Cenário* também deixaria mais fácil testar vários horários de sobreposição. No desempenho, valeria repetir os experimentos com o k6 em outra máquina, com PostgreSQL, com pausas entre as requisições e com a carga subindo aos poucos, para descobrir a partir de quantos usuários a API começa a dar erro.

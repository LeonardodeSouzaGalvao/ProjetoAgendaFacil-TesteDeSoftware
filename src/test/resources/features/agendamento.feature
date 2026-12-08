# language: pt

Funcionalidade: Realizar e consultar agendamentos
  Como cliente da AgendaFácil
  Quero criar e consultar agendamentos
  Para reservar um serviço em um horário disponível

  Cenário: Agendar um serviço disponível
    Dado que o serviço 1 está cadastrado
    Quando solicito o agendamento do serviço 1 em "2030-01-10T09:00:00"
    Então a resposta deve ser 201 e o status do agendamento deve ser "CONFIRMADO"

  Cenário: Recusar um serviço inexistente
    Dado que o serviço 99 não está cadastrado
    Quando solicito o agendamento do serviço 99 em "2030-01-10T09:00:00"
    Então a resposta deve ser 404 com o erro "SERVICO_NAO_ENCONTRADO"

  Cenário: Recusar horário que sobrepõe a duração de outro serviço
    Dado que o serviço 3 está cadastrado
    E que existe um agendamento do serviço 3 em "2030-01-10T10:00:00"
    Quando solicito o agendamento do serviço 1 em "2030-01-10T10:30:00"
    Então a resposta deve ser 409 com o erro "HORARIO_INDISPONIVEL"

  Cenário: Recusar agendamento em data passada
    Dado que o serviço 1 está cadastrado
    Quando solicito o agendamento do serviço 1 em "2000-01-01T10:00:00"
    Então a resposta deve ser 400 com o erro "DATA_PASSADA"

  Cenário: Listar dois agendamentos cadastrados
    Dado que existem dois agendamentos cadastrados
    Quando consulto a lista de agendamentos
    Então a resposta deve ser 200 e conter 2 agendamentos

# language: pt
Funcionalidade: Gerenciar tipos de postagem
  Para identificar as postagens do mural das salas por nome e cor
  Como coordenador
  Quero criar, alterar, desativar, reativar e excluir tipos de postagem,
  respeitando os tipos do sistema e a unicidade dos nomes e das cores

  Contexto:
    Dado que não existe nenhum tipo de postagem cadastrado

  # RN005
  Cenário: Os tipos do sistema são cadastrados ao iniciar
    Quando os tipos do sistema são criados
    Então existem 7 tipos de postagem
    E o tipo de postagem "Aula" é do sistema, com a cor "#D32F2F"
    E o tipo de postagem "Material didático" é do sistema, com a cor "#2E9D5B"

  Cenário: Os tipos do sistema não são duplicados ao iniciar de novo
    Dado que os tipos do sistema foram criados
    Quando os tipos do sistema são criados
    Então existem 7 tipos de postagem

  # RN001
  Cenário: Criar um tipo personalizado
    Dado que sou coordenador
    Quando eu crio o tipo de postagem "Evento" com a cor "#7B4FD1"
    Então a operação é concluída com sucesso
    E o tipo de postagem "Evento" existe, ativo, com a cor "#7B4FD1"

  Cenário: Professores não criam tipos de postagem
    Dado que sou professor
    Quando eu crio o tipo de postagem "Evento" com a cor "#7B4FD1"
    Então a operação é rejeitada por falta de autorização

  Cenário: Professores buscam tipos de postagem para escolher ao publicar
    Dado que existe o tipo de postagem "Evento" com a cor "#7B4FD1"
    E que sou professor
    Quando eu busco o tipo de postagem "Evento"
    Então o tipo encontrado tem o nome "Evento"

  # RN002
  Esquema do Cenário: O nome não se repete, ignorando maiúsculas, acentos e espaços nas pontas
    Dado que existe o tipo de postagem "Avaliação" com a cor "#D4537E"
    E que sou coordenador
    Quando eu crio o tipo de postagem "<nome>" com a cor "#000000"
    Então a operação é rejeitada com a mensagem "Já existe ou já existiu um tipo de postagem com o nome <nome>"

    Exemplos:
      | nome        |
      | Avaliação   |
      | avaliacao   |
      | AVALIAÇÃO   |
      | Avaliacao   |

  Cenário: Espaços nas pontas do nome não diferenciam nomes
    Dado que existe o tipo de postagem "Avaliação" com a cor "#D4537E"
    E que sou coordenador
    Quando eu crio o tipo de postagem "  avaliação  " com a cor "#000000"
    Então a operação é rejeitada com a mensagem "Já existe ou já existiu um tipo de postagem com o nome avaliação"

  Cenário: O nome é obrigatório
    Dado que sou coordenador
    Quando eu crio o tipo de postagem "   " com a cor "#7B4FD1"
    Então a operação é rejeitada com a mensagem "O nome do tipo de postagem é obrigatório"

  Cenário: O nome tem no máximo 40 caracteres
    Dado que sou coordenador
    Quando eu crio o tipo de postagem "Um nome de tipo de postagem grande demais" com a cor "#7B4FD1"
    Então a operação é rejeitada com a mensagem "O nome do tipo de postagem tem no máximo 40 caracteres"

  Cenário: O nome de um tipo excluído continua reservado
    Dado que sou coordenador
    E que existe o tipo de postagem "Enquete" com a cor "#0F8A8A"
    E que o tipo de postagem "Enquete" foi excluído
    Quando eu crio o tipo de postagem "enquete" com a cor "#0F8A8A"
    Então a operação é rejeitada com a mensagem "Já existe ou já existiu um tipo de postagem com o nome enquete"

  Cenário: Não é possível renomear um tipo para o nome de outro
    Dado que sou coordenador
    E que existe o tipo de postagem "Evento" com a cor "#7B4FD1"
    E que existe o tipo de postagem "Vídeo" com a cor "#E07A1F"
    Quando eu altero o tipo de postagem "Vídeo" para o nome "EVENTO" e a cor "#E07A1F"
    Então a operação é rejeitada com a mensagem "Já existe ou já existiu um tipo de postagem com o nome EVENTO"

  # RN003
  Cenário: A cor deve estar no formato #RRGGBB
    Dado que sou coordenador
    Quando eu crio o tipo de postagem "Evento" com a cor "roxo"
    Então a operação é rejeitada com a mensagem "A cor deve estar no formato #RRGGBB"

  Cenário: Dois tipos não têm a mesma cor
    Dado que sou coordenador
    E que existe o tipo de postagem "Evento" com a cor "#7B4FD1"
    Quando eu crio o tipo de postagem "Palestra" com a cor "#7b4fd1"
    Então a operação é rejeitada com a mensagem "Já existe um tipo de postagem com a cor #7B4FD1"

  Cenário: Um tipo personalizado não usa a cor de um tipo do sistema
    Dado que os tipos do sistema foram criados
    E que sou coordenador
    Quando eu crio o tipo de postagem "Evento" com a cor "#D32F2F"
    Então a operação é rejeitada com a mensagem "Já existe um tipo de postagem com a cor #D32F2F"

  Cenário: A cor de um tipo desativado continua ocupada
    Dado que sou coordenador
    E que existe o tipo de postagem "Evento" com a cor "#7B4FD1"
    E que o tipo de postagem "Evento" foi desativado
    Quando eu crio o tipo de postagem "Palestra" com a cor "#7B4FD1"
    Então a operação é rejeitada com a mensagem "Já existe um tipo de postagem com a cor #7B4FD1"

  Cenário: A cor de um tipo excluído fica livre
    Dado que sou coordenador
    E que existe o tipo de postagem "Evento" com a cor "#7B4FD1"
    E que o tipo de postagem "Evento" foi excluído
    Quando eu crio o tipo de postagem "Palestra" com a cor "#7B4FD1"
    Então a operação é concluída com sucesso

  Cenário: Um tipo não muda para a cor de outro
    Dado que sou coordenador
    E que existe o tipo de postagem "Evento" com a cor "#7B4FD1"
    E que existe o tipo de postagem "Vídeo" com a cor "#E07A1F"
    Quando eu altero o tipo de postagem "Vídeo" para o nome "Vídeo" e a cor "#7B4FD1"
    Então a operação é rejeitada com a mensagem "Já existe um tipo de postagem com a cor #7B4FD1"

  Cenário: Um tipo personalizado muda de nome e mantém a própria cor
    Dado que sou coordenador
    E que existe o tipo de postagem "Evento" com a cor "#7B4FD1"
    Quando eu altero o tipo de postagem "Evento" para o nome "Palestra" e a cor "#7B4FD1"
    Então a operação é concluída com sucesso
    E o tipo de postagem "Palestra" existe, ativo, com a cor "#7B4FD1"

  # RN004
  Esquema do Cenário: A cor do texto é escolhida pelo contraste com a cor de fundo
    Então sobre a cor "<fundo>" o texto fica "<texto>"

    Exemplos:
      | fundo   | texto   |
      | #E0A800 | #000000 |
      | #FFFFFF | #000000 |
      | #D32F2F | #FFFFFF |
      | #1E6FD9 | #FFFFFF |
      | #000000 | #FFFFFF |

  # RN005
  Cenário: Tipos do sistema não mudam de nome nem de cor
    Dado que os tipos do sistema foram criados
    E que sou coordenador
    Quando eu altero o tipo de postagem "Aula" para o nome "Aula ao vivo" e a cor "#B71C1C"
    Então a operação é rejeitada com a mensagem "Os tipos de postagem do sistema não podem ser alterados"
    E o tipo de postagem "Aula" é do sistema, com a cor "#D32F2F"

  Cenário: Tipos do sistema não podem ser desativados
    Dado que os tipos do sistema foram criados
    E que sou coordenador
    Quando eu desativo o tipo de postagem "Comunicado"
    Então a operação é rejeitada com a mensagem "Os tipos de postagem do sistema não podem ser desativados"

  Cenário: Tipos do sistema não podem ser excluídos
    Dado que os tipos do sistema foram criados
    E que sou coordenador
    Quando eu excluo o tipo de postagem "Extra"
    Então a operação é rejeitada com a mensagem "Os tipos de postagem do sistema não podem ser excluídos"
    E existem 7 tipos de postagem

  Cenário: Não é possível criar um tipo do sistema
    Dado que sou coordenador
    Quando eu crio um tipo de postagem do sistema "Aula 2" com a cor "#D32F2F"
    Então a operação é rejeitada com a mensagem "Tipos de postagem do sistema não podem ser criados nem trocados"

  # RN006
  Cenário: Excluir um tipo personalizado, mesmo com postagens
    Dado que sou coordenador
    E que existe o tipo de postagem "Evento" com a cor "#7B4FD1"
    Quando eu peço a quantidade de postagens do tipo "Evento"
    E eu excluo o tipo de postagem "Evento"
    Então a quantidade de postagens informada é 0
    E a operação é concluída com sucesso
    E o tipo de postagem "Evento" não existe mais

  Cenário: Professores não excluem tipos de postagem
    Dado que existe o tipo de postagem "Evento" com a cor "#7B4FD1"
    E que sou professor
    Quando eu excluo o tipo de postagem "Evento"
    Então a operação é rejeitada por falta de autorização

  # RN007
  Cenário: Desativar e reativar um tipo personalizado
    Dado que sou coordenador
    E que existe o tipo de postagem "Dica da semana" com a cor "#E07A1F"
    Quando eu desativo o tipo de postagem "Dica da semana"
    Então o tipo de postagem "Dica da semana" está inativo
    Quando eu reativo o tipo de postagem "Dica da semana"
    Então o tipo de postagem "Dica da semana" existe, ativo, com a cor "#E07A1F"

  Cenário: Não é possível desativar um tipo já desativado
    Dado que sou coordenador
    E que existe o tipo de postagem "Dica da semana" com a cor "#E07A1F"
    E que o tipo de postagem "Dica da semana" foi desativado
    Quando eu desativo o tipo de postagem "Dica da semana"
    Então a operação é rejeitada com a mensagem "O tipo de postagem Dica da semana já está desativado"

  Cenário: Não é possível reativar um tipo ativo
    Dado que sou coordenador
    E que existe o tipo de postagem "Evento" com a cor "#7B4FD1"
    Quando eu reativo o tipo de postagem "Evento"
    Então a operação é rejeitada com a mensagem "O tipo de postagem Evento já está ativo"

  Cenário: A alteração não desativa o tipo
    Dado que sou coordenador
    E que existe o tipo de postagem "Evento" com a cor "#7B4FD1"
    Quando eu altero o tipo de postagem "Evento" para inativo
    Então a operação é rejeitada com a mensagem "Para desativar ou reativar um tipo de postagem, use as ações de desativar e reativar"

  Cenário: Professores não desativam tipos de postagem
    Dado que existe o tipo de postagem "Evento" com a cor "#7B4FD1"
    E que sou professor
    Quando eu desativo o tipo de postagem "Evento"
    Então a operação é rejeitada por falta de autorização

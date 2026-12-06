# language: pt
Funcionalidade: Gerenciamento de matérias (F10)
  Para que salas, processos seletivos e históricos usem as mesmas matérias
  Como coordenador
  Quero cadastrar, editar, arquivar, desarquivar e excluir matérias

  Contexto:
    Dado que não existe nenhuma matéria cadastrada
    E que "helena@ajudanois.edu" e "ricardo@ajudanois.edu" são professores ativos

  Cenário: Coordenador cadastra uma matéria (RN001, RN011)
    Dado que sou coordenador
    Quando eu cadastro a matéria "00008" "Algoritmos e estrutura de dados" com o professor "helena@ajudanois.edu"
    Então a matéria "00008" passa a existir ativa

  Cenário: Professor não cadastra matéria (RN001)
    Dado que sou professor
    Quando eu cadastro a matéria "00008" "Algoritmos e estrutura de dados" com o professor "helena@ajudanois.edu"
    Então a ação é recusada por falta de autorização

  Cenário: Código repetido, mesmo de matéria arquivada (RN002)
    Dado que sou coordenador
    E que existe a matéria arquivada "00030" "Cálculo I" com o professor "ricardo@ajudanois.edu"
    Quando eu cadastro a matéria "00030" "Cálculo II" com o professor "ricardo@ajudanois.edu"
    Então a ação é recusada com a mensagem "Já existe uma matéria com o código 00030, ativa ou arquivada"

  Esquema do Cenário: Dados inválidos (RN002, RN003, RN011)
    Dado que sou coordenador
    Quando eu cadastro a matéria "<codigo>" "<nome>" com o professor "<professor>"
    Então a ação é recusada com a mensagem "<mensagem>"

    Exemplos:
      | codigo | nome       | professor             | mensagem                                          |
      | ABC12  | Algoritmos | helena@ajudanois.edu  | O código da matéria deve ter só números, com até 10 dígitos |
      | 00010  |            | helena@ajudanois.edu  | Informe o nome da matéria                         |
      | 00010  | Algoritmos |                       | A matéria precisa ter pelo menos um professor     |
      | 00010  | Algoritmos | diego@ajudanois.edu   | diego@ajudanois.edu não é um professor ativo      |

  Cenário: Código não muda com a matéria em uso (RN004)
    Dado que sou coordenador
    E que existe a matéria "00008" "Algoritmos" com o professor "helena@ajudanois.edu"
    E que a matéria "00008" é usada por uma sala
    Quando eu altero o código da matéria "00008" para "00009"
    Então a ação é recusada com a mensagem "O código não pode ser alterado porque a matéria já é usada por salas ou processos seletivos"

  Cenário: Nome muda mesmo com a matéria em uso (RN004)
    Dado que sou coordenador
    E que existe a matéria "00008" "Algoritmos" com o professor "helena@ajudanois.edu"
    E que a matéria "00008" é usada por uma sala
    Quando eu altero o nome da matéria "00008" para "Algoritmos I"
    Então a matéria "00008" passa a se chamar "Algoritmos I"

  Cenário: Arquivar e desarquivar (RN005, RN007)
    Dado que sou coordenador
    E que existe a matéria "00008" "Algoritmos" com o professor "helena@ajudanois.edu"
    Quando eu arquivo a matéria "00008"
    Então a matéria "00008" fica arquivada
    Quando eu desarquivo a matéria "00008"
    Então a matéria "00008" passa a existir ativa

  Cenário: Matéria usada não pode ser excluída (RN009)
    Dado que sou coordenador
    E que existe a matéria "00008" "Algoritmos" com o professor "helena@ajudanois.edu"
    E que a matéria "00008" é usada por uma sala
    Quando eu excluo a matéria "00008"
    Então a ação é recusada com a mensagem "A matéria já foi usada por salas ou processos seletivos: ela só pode ser arquivada"

  Cenário: Matéria nunca usada pode ser excluída (RN009)
    Dado que sou coordenador
    E que existe a matéria "00031" "Cálculo I" com o professor "ricardo@ajudanois.edu"
    Quando eu excluo a matéria "00031"
    Então a matéria "00031" não existe mais

  Cenário: Professor em sala ativa não sai da matéria (RN012)
    Dado que sou coordenador
    E que existe a matéria "00008" "Algoritmos" com os professores "helena@ajudanois.edu" e "ricardo@ajudanois.edu"
    E que "helena@ajudanois.edu" está na sala ativa "Algoritmos · Turma A" da matéria "00008"
    Quando eu deixo só o professor "ricardo@ajudanois.edu" na matéria "00008"
    Então a ação é recusada com a mensagem "helena@ajudanois.edu não pode ser retirado da matéria porque participa das salas ativas: Algoritmos · Turma A"

  Cenário: Os professores da matéria arquivada não mudam (RN008)
    Dado que sou coordenador
    E que existe a matéria arquivada "00030" "Cálculo I" com o professor "ricardo@ajudanois.edu"
    Quando eu deixo só o professor "helena@ajudanois.edu" na matéria "00030"
    Então a ação é recusada com a mensagem "Os professores de uma matéria arquivada não podem ser alterados"

  Cenário: O nome da matéria arquivada ainda pode mudar (RN008)
    Dado que sou coordenador
    E que existe a matéria arquivada "00030" "Cálculo I" com o professor "ricardo@ajudanois.edu"
    Quando eu altero o nome da matéria "00030" para "Cálculo 1"
    Então a matéria "00030" passa a se chamar "Cálculo 1"

  Cenário: Alterar os professores da matéria publica evento para o histórico (RN011)
    Dado que sou coordenador
    E que existe a matéria "00008" "Algoritmos" com o professor "helena@ajudanois.edu"
    Quando eu deixo só o professor "ricardo@ajudanois.edu" na matéria "00008"
    Então é publicado o evento de alteração de professores da matéria "00008" adicionando "ricardo@ajudanois.edu" e removendo "helena@ajudanois.edu"

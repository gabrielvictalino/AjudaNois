# language: pt
Funcionalidade: Registro de presença
  Para saber quem participou de cada monitoria
  Como monitor, professor ou coordenador
  Quero abrir chamadas pelo link ou manuais, marcar e retirar presenças, encerrar e cancelar,
  e cada aluno quer ver o próprio percentual de presença em cada sala

  Contexto:
    Dado que a sala "Algoritmos" está ativa para a chamada, com o professor "helena@ajudanois.edu", o monitor "carla@aluno.edu" e os alunos "lucas@aluno.edu, ana@aluno.edu"
    E que o relógio marca "2026-11-12T14:00"

  # RN001
  Cenário: O professor da sala abre uma chamada pelo link
    Dado que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu abro na sala "Algoritmos" a chamada "Monitoria de 12/11" pelo link
    Então a chamada aceita a operação
    E a chamada "Monitoria de 12/11" está aberta
    E a chamada "Monitoria de 12/11" tem link de presença
    E a chamada "Monitoria de 12/11" foi aberta por "helena@ajudanois.edu" no dia "2026-11-12"

  # RN003
  Cenário: A chamada pode ser ligada a uma aula da sala
    Dado que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu abro na sala "Algoritmos" a chamada "Aula 3" pelo link, ligada à aula "7" da sala "Algoritmos"
    Então a chamada aceita a operação
    E a chamada "Aula 3" está ligada à aula "7"

  Cenário: A chamada não é aberta antes de a aula começar
    Dado que acesso a presença como professor "helena@ajudanois.edu"
    E que a aula começa daqui a 3 horas
    Quando eu abro na sala "Algoritmos" a chamada "Aula 3" pelo link, ligada à aula "7" da sala "Algoritmos"
    Então a chamada recusa a operação com a mensagem "A chamada desta aula só pode ser aberta depois que a aula começar"

  Cenário: A aula ligada é da própria sala
    Dado que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu abro na sala "Algoritmos" a chamada "Aula 3" pelo link, ligada à aula "8" da sala "Cálculo"
    Então a chamada recusa a operação com a mensagem "Escolha uma aula publicada no mural desta sala"

  Cenário: O monitor alocado na sala abre uma chamada
    Dado que acesso a presença como aluno "carla@aluno.edu"
    Quando eu abro na sala "Algoritmos" a chamada "Monitoria" pelo link
    Então a chamada aceita a operação

  Cenário: O coordenador abre uma chamada em qualquer sala
    Dado que acesso a presença como coordenador "coordenacao@ajudanois.edu"
    Quando eu abro na sala "Algoritmos" a chamada "Monitoria" manual
    Então a chamada aceita a operação

  Cenário: Um aluno da sala não abre chamada
    Dado que acesso a presença como aluno "lucas@aluno.edu"
    Quando eu abro na sala "Algoritmos" a chamada "Monitoria" pelo link
    Então a chamada recusa a operação com a mensagem "Só o monitor, o professor da sala e a coordenação abrem chamadas"

  Cenário: Um professor de fora da sala não abre chamada
    Dado que acesso a presença como professor "ricardo@ajudanois.edu"
    Quando eu abro na sala "Algoritmos" a chamada "Monitoria" pelo link
    Então a chamada recusa a operação com a mensagem "Só o monitor, o professor da sala e a coordenação abrem chamadas"

  Cenário: O título é obrigatório
    Dado que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu abro na sala "Algoritmos" a chamada "  " pelo link
    Então a chamada recusa a operação com a mensagem "Informe o título da chamada"

  Cenário: Só o título muda na edição
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu altero o título da chamada "Monitoria" para "Monitoria · Laços"
    Então a chamada aceita a operação
    E existe a chamada "Monitoria · Laços"

  Cenário: Um aluno não edita a chamada
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que acesso a presença como aluno "lucas@aluno.edu"
    Quando eu altero o título da chamada "Monitoria" para "Outra"
    Então a chamada recusa a operação por falta de autorização

  # RN002
  Cenário: A sala tem no máximo uma chamada por dia
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu abro na sala "Algoritmos" a chamada "Outra monitoria" manual
    Então a chamada recusa a operação com a mensagem "A sala já tem uma chamada hoje"

  Cenário: A chamada cancelada não conta para o limite do dia
    Dado que existe na sala "Algoritmos" a chamada "Por engano" pelo link
    E que a chamada "Por engano" foi cancelada
    E que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu abro na sala "Algoritmos" a chamada "Monitoria" pelo link
    Então a chamada aceita a operação

  Cenário: No dia seguinte a sala pode ter outra chamada
    Dado que existe na sala "Algoritmos" a chamada "Ontem" pelo link
    E o relógio avança 25 horas
    E que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu abro na sala "Algoritmos" a chamada "Hoje" pelo link
    Então a chamada aceita a operação

  # RN003 e RN005
  Cenário: O aluno da sala marca presença pelo link
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que acesso a presença como aluno "lucas@aluno.edu"
    Quando eu marco presença pelo link da chamada "Monitoria"
    Então a chamada aceita a operação
    E "lucas@aluno.edu" está presente na chamada "Monitoria" pelo link, às "2026-11-12T14:00"

  Cenário: Os links de chamadas diferentes são diferentes
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E o relógio avança 25 horas
    E que existe na sala "Algoritmos" a chamada "Monitoria seguinte" pelo link
    Então as chamadas "Monitoria" e "Monitoria seguinte" têm links diferentes

  Cenário: O aluno marca presença uma única vez
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que acesso a presença como aluno "lucas@aluno.edu"
    E que eu marquei presença pelo link da chamada "Monitoria"
    Quando eu marco presença pelo link da chamada "Monitoria"
    Então a chamada recusa a operação com a mensagem "Você já marcou presença nesta chamada"

  Cenário: Quem não participa da sala não marca presença
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que acesso a presença como aluno "bruno@aluno.edu"
    Quando eu marco presença pelo link da chamada "Monitoria"
    Então a chamada recusa a operação com a mensagem "Você não faz parte desta sala"

  Cenário: O código de presença precisa existir
    Dado que acesso a presença como aluno "lucas@aluno.edu"
    Quando eu marco presença pelo código "ZZZZZZ"
    Então a chamada recusa a operação com a mensagem "Link de presença inválido: confira o endereço"

  # RN004
  Cenário: O professor não marca a própria presença pelo link
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu marco presença pelo link da chamada "Monitoria"
    Então a chamada recusa a operação com a mensagem "Você não faz parte desta sala"

  # RN006
  Cenário: A chamada fecha sozinha no tempo limite
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link, com tempo limite de 2 horas
    E o relógio avança 2 horas
    E que acesso a presença como aluno "ana@aluno.edu"
    Quando eu marco presença pelo link da chamada "Monitoria"
    Então a chamada recusa a operação com a mensagem "A chamada já foi encerrada"
    E a chamada "Monitoria" está encerrada
    E "ana@aluno.edu" está ausente na chamada "Monitoria"

  Cenário: Sem tempo limite, a chamada fecha sozinha em 24 horas
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E o relógio avança 23 horas
    Então a chamada "Monitoria" está aberta
    Quando o relógio avança 1 horas
    Então a chamada "Monitoria" está encerrada

  Esquema do Cenário: O tempo limite vai de 1 a 24 horas
    Dado que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu abro na sala "Algoritmos" a chamada "Monitoria" pelo link, com tempo limite de <horas> horas
    Então a chamada recusa a operação com a mensagem "O tempo limite da chamada vai de 1 a 24 horas"

    Exemplos:
      | horas |
      | 0     |
      | 25    |

  Cenário: Quem gerencia encerra a chamada
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que acesso a presença como aluno "carla@aluno.edu"
    Quando eu encerro a chamada "Monitoria"
    Então a chamada aceita a operação
    E a chamada "Monitoria" está encerrada
    E "lucas@aluno.edu" está ausente na chamada "Monitoria"

  Cenário: A chamada encerrada não é encerrada de novo
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que a chamada "Monitoria" foi encerrada
    E que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu encerro a chamada "Monitoria"
    Então a chamada recusa a operação com a mensagem "A chamada já foi encerrada"

  # RN007
  Cenário: Quem gerencia marca a presença de um aluno
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu marco a presença de "ana@aluno.edu" na chamada "Monitoria"
    Então a chamada aceita a operação
    E "ana@aluno.edu" está presente na chamada "Monitoria", marcada à mão por "helena@ajudanois.edu"

  Cenário: A presença manual vale também com a chamada encerrada
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que a chamada "Monitoria" foi encerrada
    E que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu marco a presença de "ana@aluno.edu" na chamada "Monitoria"
    Então a chamada aceita a operação
    E "ana@aluno.edu" está presente na chamada "Monitoria", marcada à mão por "helena@ajudanois.edu"

  Cenário: Quem gerencia retira a presença de um aluno
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que "lucas@aluno.edu" marcou presença pelo link da chamada "Monitoria"
    E que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu retiro a presença de "lucas@aluno.edu" na chamada "Monitoria"
    Então a chamada aceita a operação
    E "lucas@aluno.edu" está ausente na chamada "Monitoria"

  Cenário: Só alunos da sala recebem presença
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu marco a presença de "bruno@aluno.edu" na chamada "Monitoria"
    Então a chamada recusa a operação com a mensagem "bruno@aluno.edu não é aluno da sala"

  Cenário: Um aluno não marca a presença de outro
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que acesso a presença como aluno "lucas@aluno.edu"
    Quando eu marco a presença de "ana@aluno.edu" na chamada "Monitoria"
    Então a chamada recusa a operação por falta de autorização

  # RN008
  Cenário: A chamada cancelada não aceita presenças
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu cancelo a chamada "Monitoria"
    Então a chamada aceita a operação
    E a chamada "Monitoria" está cancelada
    Quando eu marco a presença de "ana@aluno.edu" na chamada "Monitoria"
    Então a chamada recusa a operação com a mensagem "A chamada foi cancelada"

  Cenário: A chamada cancelada não conta no percentual
    Dado que existe na sala "Algoritmos" a chamada "Primeira" pelo link
    E que "lucas@aluno.edu" marcou presença pelo link da chamada "Primeira"
    E que a chamada "Primeira" foi encerrada
    E o relógio avança 25 horas
    E que existe na sala "Algoritmos" a chamada "Segunda" pelo link
    E que a chamada "Segunda" foi cancelada
    Então a frequência de "lucas@aluno.edu" na sala "Algoritmos" é de 1 presença em 1 chamada encerrada, 100%

  # RN009
  Cenário: O percentual é presenças sobre chamadas encerradas
    Dado que existe na sala "Algoritmos" a chamada "Primeira" pelo link
    E que "lucas@aluno.edu" marcou presença pelo link da chamada "Primeira"
    E que a chamada "Primeira" foi encerrada
    E o relógio avança 25 horas
    E que existe na sala "Algoritmos" a chamada "Segunda" pelo link
    E que a chamada "Segunda" foi encerrada
    E o relógio avança 25 horas
    E que existe na sala "Algoritmos" a chamada "Terceira" pelo link
    E que "lucas@aluno.edu" marcou presença pelo link da chamada "Terceira"
    Então a frequência de "lucas@aluno.edu" na sala "Algoritmos" é de 1 presença em 2 chamadas encerradas, 50%

  # RN010
  Cenário: Chamadas de antes da entrada do aluno não contam
    Dado que existe na sala "Algoritmos" a chamada "Antes" pelo link
    E que a chamada "Antes" foi encerrada
    E o relógio avança 25 horas
    E que "bruno@aluno.edu" entrou depois na sala "Algoritmos"
    E que existe na sala "Algoritmos" a chamada "Depois" pelo link
    E que "bruno@aluno.edu" marcou presença pelo link da chamada "Depois"
    E que a chamada "Depois" foi encerrada
    Então a frequência de "bruno@aluno.edu" na sala "Algoritmos" é de 1 presença em 1 chamada encerrada, 100%

  Cenário: O aluno que entra no dia da chamada pode marcar presença
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que "bruno@aluno.edu" entrou depois na sala "Algoritmos"
    E que acesso a presença como aluno "bruno@aluno.edu"
    Quando eu marco presença pelo link da chamada "Monitoria"
    Então a chamada aceita a operação
    E "bruno@aluno.edu" está presente na chamada "Monitoria" pelo link, às "2026-11-12T14:00"

  # RN012
  Cenário: Numa sala arquivada não se abre chamada
    Dado que a coordenação arquivou a sala "Algoritmos"
    E que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu abro na sala "Algoritmos" a chamada "Monitoria" pelo link
    Então a chamada recusa a operação com a mensagem "A sala está arquivada: não é possível abrir chamadas"

  Cenário: A chamada aberta de uma sala arquivada fica encerrada
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que a coordenação arquivou a sala "Algoritmos"
    E que acesso a presença como aluno "lucas@aluno.edu"
    Quando eu marco presença pelo link da chamada "Monitoria"
    Então a chamada recusa a operação com a mensagem "A chamada já foi encerrada"
    E a chamada "Monitoria" está encerrada

  Cenário: A chamada encerrada pelo arquivamento não reabre quando a sala é desarquivada
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que a coordenação arquivou a sala "Algoritmos"
    E que a coordenação desarquivou a sala "Algoritmos"
    E que acesso a presença como aluno "lucas@aluno.edu"
    Quando eu marco presença pelo link da chamada "Monitoria"
    Então a chamada recusa a operação com a mensagem "A chamada já foi encerrada"
    E a chamada "Monitoria" está encerrada

  Cenário: O aluno que saiu da sala continua com o histórico de presença
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" pelo link
    E que "ana@aluno.edu" marcou presença pelo link da chamada "Monitoria"
    E que a chamada "Monitoria" foi encerrada
    E que "ana@aluno.edu" deixou a sala "Algoritmos"
    Então a frequência de "ana@aluno.edu" na sala "Algoritmos" é de 1 presença em 1 chamada encerrada, 100%

  # RN014
  Cenário: A chamada manual não tem link
    Dado que acesso a presença como professor "helena@ajudanois.edu"
    Quando eu abro na sala "Algoritmos" a chamada "Monitoria" manual
    Então a chamada aceita a operação
    E a chamada "Monitoria" não tem link de presença

  Cenário: Na chamada manual o aluno não marca a própria presença
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" manual
    E que acesso a presença como aluno "lucas@aluno.edu"
    Quando eu marco a minha presença na chamada "Monitoria"
    Então a chamada recusa a operação com a mensagem "Nesta chamada a presença é marcada pelo monitor ou pelo professor"

  Cenário: Na chamada manual quem gerencia marca a presença
    Dado que existe na sala "Algoritmos" a chamada "Monitoria" manual
    E que acesso a presença como aluno "carla@aluno.edu"
    Quando eu marco a presença de "lucas@aluno.edu" na chamada "Monitoria"
    E eu encerro a chamada "Monitoria"
    Então "lucas@aluno.edu" está presente na chamada "Monitoria", marcada à mão por "carla@aluno.edu"
    E "ana@aluno.edu" está ausente na chamada "Monitoria"

# language: pt
Funcionalidade: Gerenciamento de salas (F04)
  Para que a monitoria aconteça num lugar com professores, monitores e alunos
  Como professor ou coordenador
  Quero criar, editar, arquivar e excluir salas, e os alunos entram por convite ou código

  Contexto:
    Dado que a matéria ativa "00008" é lecionada por "helena@ajudanois.edu, ricardo@ajudanois.edu"
    E que a matéria ativa "00030" é lecionada por "ricardo@ajudanois.edu"
    E que os alunos cadastrados são "lucas@aluno.edu, ana@aluno.edu, bruno@aluno.edu"

  Cenário: Professor cria uma sala da matéria que leciona (RN001, RN004, RN006)
    Dado que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu crio a sala "Algoritmos · Turma A" da matéria "00008" com no máximo 2 monitores
    Então a sala "Algoritmos · Turma A" fica ativa, com os professores "helena@ajudanois.edu" e um código de convite

  Cenário: Duas salas podem ter o mesmo nome (RN002)
    Dado que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu crio a sala "Algoritmos" da matéria "00008" com no máximo 2 monitores
    E eu crio a sala "Algoritmos" da matéria "00008" com no máximo 1 monitores
    Então existem 2 salas com o nome "Algoritmos" e códigos de convite diferentes

  Cenário: Aluno não cria sala (RN001)
    Dado que estou logado como "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu crio a sala "Algoritmos · Turma A" da matéria "00008" com no máximo 2 monitores
    Então a sala é recusada por falta de autorização

  Cenário: Professor só cria salas das matérias que leciona (RN003)
    Dado que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu crio a sala "Cálculo · Turma B" da matéria "00030" com no máximo 1 monitores
    Então a sala é recusada com a mensagem "Você só cria salas das matérias que leciona"

  Cenário: Coordenador cria sala de qualquer matéria ativa e entra nela como professor (RN003, RN004)
    Dado que estou logado como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu crio a sala "Cálculo · Turma B" da matéria "00030" com no máximo 1 monitores
    Então a sala "Cálculo · Turma B" fica ativa, com os professores "coordenacao@ajudanois.edu" e um código de convite

  Cenário: Matéria arquivada não recebe sala nova (RN003)
    Dado que estou logado como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    E que a matéria "00030" está arquivada
    Quando eu crio a sala "Cálculo · Turma B" da matéria "00030" com no máximo 1 monitores
    Então a sala é recusada com a mensagem "A matéria está arquivada: escolha uma matéria ativa"

  Esquema do Cenário: Dados inválidos (RN002, RN005)
    Dado que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu crio a sala "<nome>" da matéria "00008" com no máximo <maximo> monitores
    Então a sala é recusada com a mensagem "<mensagem>"

    Exemplos:
      | nome                                                          | maximo | mensagem                                                   |
      |                                                               | 2      | Informe o nome da sala                                     |
      | Uma sala com um nome comprido demais para caber no limite de sessenta letras | 2      | O nome da sala tem no máximo 60 caracteres                 |
      | Algoritmos                                                    | -1     | O máximo de monitores é um número igual ou maior que zero  |

  Cenário: Só entram na sala professores que lecionam a matéria (RN004)
    Dado que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu crio a sala "Algoritmos · Turma A" da matéria "00008" com o professor "diego@ajudanois.edu"
    Então a sala é recusada com a mensagem "diego@ajudanois.edu não leciona a matéria da sala"

  Cenário: A sala sempre tem pelo menos um professor (RN004)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu deixo a sala "Algoritmos · Turma A" sem professores
    Então a sala é recusada com a mensagem "A sala precisa ter pelo menos um professor"

  Cenário: Professor só edita as salas de que participa e o coordenador edita qualquer uma (RN001)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que estou logado como "ricardo@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu mudo o nome da sala "Algoritmos · Turma A" para "Algoritmos · Turma B"
    Então a sala é recusada por falta de autorização
    Dado que estou logado como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu mudo o nome da sala "Algoritmos · Turma A" para "Algoritmos · Turma B"
    Então existe a sala "Algoritmos · Turma B"

  Cenário: A matéria não muda depois que a sala tem monitores (RN003)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "ricardo@ajudanois.edu"
    E que "ana@aluno.edu" é monitor da sala "Algoritmos · Turma A"
    E que estou logado como "ricardo@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu mudo a matéria da sala "Algoritmos · Turma A" para "00030"
    Então a sala é recusada com a mensagem "A matéria não pode mais ser alterada porque a sala já tem monitores ou está vinculada a um processo seletivo"

  Cenário: O máximo de monitores bloqueia novas alocações, sem remover ninguém (RN005)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que "ana@aluno.edu" é monitor da sala "Algoritmos · Turma A"
    E que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu mudo o máximo de monitores da sala "Algoritmos · Turma A" para 0
    Então a sala "Algoritmos · Turma A" continua com 1 monitores
    Quando o processo seletivo aloca "bruno@aluno.edu" como monitor da sala "Algoritmos · Turma A"
    Então a sala é recusada com a mensagem "A sala já tem o máximo de monitores"

  Cenário: Aluno entra pelo código e não entra duas vezes (RN007, RN009)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que estou logado como "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu entro com o código da sala "Algoritmos · Turma A"
    Então "lucas@aluno.edu" é aluno da sala "Algoritmos · Turma A"
    Quando eu entro com o código da sala "Algoritmos · Turma A"
    Então a sala é recusada com a mensagem "Você já participa da sala Algoritmos · Turma A"

  Cenário: Código novo invalida o anterior (RN006, RN007)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que guardei o código da sala "Algoritmos · Turma A"
    Quando eu gero um código novo para a sala "Algoritmos · Turma A"
    E que estou logado como "lucas@aluno.edu" com o papel "ALUNO"
    E eu entro com o código guardado
    Então a sala é recusada com a mensagem "Este código de convite foi substituído por um novo: peça o código atual ao professor"

  Esquema do Cenário: Código inválido é recusado com o motivo (RN007)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que estou logado como "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu entro com o código "<codigo>"
    Então a sala é recusada com a mensagem "Código de convite inválido: confira as letras e os números"

    Exemplos:
      | codigo   |
      | 12       |
      | ZZZ-9999 |

  Cenário: Código de sala arquivada é recusado com o motivo (RN007, RN011)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que a sala "Algoritmos · Turma A" está arquivada
    E que estou logado como "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu entro com o código da sala "Algoritmos · Turma A"
    Então a sala é recusada com a mensagem "A sala Algoritmos · Turma A está arquivada e não aceita novas entradas"

  Cenário: Convite por e-mail para vários alunos de uma vez (RN008)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que "ana@aluno.edu" é aluno da sala "Algoritmos · Turma A"
    E que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu convido "lucas@aluno.edu, ana@aluno.edu, diego@aluno.edu" para a sala "Algoritmos · Turma A"
    Então são convidados "lucas@aluno.edu"
    E "ana@aluno.edu" não é convidado porque "já participa da sala"
    E "diego@aluno.edu" não é convidado porque "não é um aluno cadastrado"
    Quando eu convido "lucas@aluno.edu" para a sala "Algoritmos · Turma A"
    Então "lucas@aluno.edu" não é convidado porque "já tem um convite pendente"

  Cenário: Entrar pelo código aceita o convite pendente (RN008)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que "lucas@aluno.edu" foi convidado para a sala "Algoritmos · Turma A" há 2 dias
    E que estou logado como "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu entro com o código da sala "Algoritmos · Turma A"
    Então o convite de "lucas@aluno.edu" para a sala "Algoritmos · Turma A" fica "ACEITO"

  Cenário: O convite expira em 7 dias e o aluno pode ser convidado de novo (RN008)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que "lucas@aluno.edu" foi convidado para a sala "Algoritmos · Turma A" há 8 dias
    E que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Então o convite de "lucas@aluno.edu" para a sala "Algoritmos · Turma A" fica "EXPIRADO"
    Quando eu convido "lucas@aluno.edu" para a sala "Algoritmos · Turma A"
    Então são convidados "lucas@aluno.edu"

  Cenário: Aluno recusa o convite (RN008)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que "lucas@aluno.edu" foi convidado para a sala "Algoritmos · Turma A" há 1 dias
    E que estou logado como "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu recuso o convite da sala "Algoritmos · Turma A"
    Então o convite de "lucas@aluno.edu" para a sala "Algoritmos · Turma A" fica "RECUSADO"
    E "lucas@aluno.edu" não é aluno da sala "Algoritmos · Turma A"

  Cenário: Aluno sai e professor remove aluno (RN010)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que "lucas@aluno.edu" é aluno da sala "Algoritmos · Turma A"
    E que "ana@aluno.edu" é aluno da sala "Algoritmos · Turma A"
    E que estou logado como "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu saio da sala "Algoritmos · Turma A"
    Então "lucas@aluno.edu" não é aluno da sala "Algoritmos · Turma A"
    Dado que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu removo "ana@aluno.edu" da sala "Algoritmos · Turma A"
    Então "ana@aluno.edu" não é aluno da sala "Algoritmos · Turma A"

  Cenário: Sala arquivada é somente para leitura e pode ser desarquivada (RN011)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu arquivo a sala "Algoritmos · Turma A"
    Então a sala "Algoritmos · Turma A" fica na situação "ARQUIVADA"
    Quando eu convido "lucas@aluno.edu" para a sala "Algoritmos · Turma A"
    Então a sala é recusada por falta de autorização
    Quando eu desarquivo a sala "Algoritmos · Turma A"
    Então a sala "Algoritmos · Turma A" fica na situação "ATIVA"

  Cenário: Somente o coordenador exclui salas (RN012)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu excluo a sala "Algoritmos · Turma A"
    Então a sala é recusada por falta de autorização

  Cenário: A sala excluída volta para a situação anterior ao ser restaurada (RN012)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que a sala "Algoritmos · Turma A" está arquivada
    E que estou logado como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu excluo a sala "Algoritmos · Turma A"
    Então a sala "Algoritmos · Turma A" fica na situação "EXCLUIDA"
    E "helena@ajudanois.edu" não vê mais a sala "Algoritmos · Turma A"
    Quando eu restauro a sala "Algoritmos · Turma A"
    Então a sala "Algoritmos · Turma A" fica na situação "ARQUIVADA"

  Cenário: Depois de 30 dias a sala excluída não volta mais e é apagada (RN012)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que a sala "Algoritmos · Turma A" foi excluída há 31 dias
    E que estou logado como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu restauro a sala "Algoritmos · Turma A"
    Então a sala é recusada com a mensagem "O prazo de 30 dias para restaurar a sala já terminou"
    Quando as salas excluídas vencidas são apagadas
    Então a sala "Algoritmos · Turma A" não existe mais

  Cenário: Sala em processo seletivo em andamento não é arquivada nem excluída (RN013)
    Dado que existe a sala "Algoritmos · Turma A" da matéria "00008" com o professor "helena@ajudanois.edu"
    E que a sala "Algoritmos · Turma A" está num processo seletivo em andamento
    E que estou logado como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu arquivo a sala "Algoritmos · Turma A"
    Então a sala é recusada com a mensagem "A sala está vinculada a um processo seletivo com inscrições abertas ou em avaliação"
    Quando eu excluo a sala "Algoritmos · Turma A"
    Então a sala é recusada com a mensagem "A sala está vinculada a um processo seletivo com inscrições abertas ou em avaliação"

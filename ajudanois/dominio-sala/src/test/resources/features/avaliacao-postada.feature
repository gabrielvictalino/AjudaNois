# language: pt
Funcionalidade: Avaliação postada pelo professor
  Para saber o que os alunos acham dos monitores da sala
  Como professor da sala
  Quero postar uma avaliação, uma única vez por sala, e acompanhar as respostas anônimas dos alunos

  Contexto:
    Dado a sala da avaliação postada, com a professora "helena@ajudanois.edu", os monitores "bruno@aluno.edu" e "carla@aluno.edu" e os alunos "lucas@aluno.edu" e "ana@aluno.edu"

  # RN004
  Cenário: A professora da sala posta a avaliação
    Dado que "helena@ajudanois.edu" usa a avaliação postada
    Quando é postada a avaliação "Avaliação do monitor · Algoritmos" com prazo daqui a 10 dias
    Então a ação na avaliação postada é concluída
    E a sala tem a avaliação postada "Avaliação do monitor · Algoritmos"

  Cenário: A avaliação é postada uma única vez por sala
    Dado que a avaliação postada da sala está aberta até daqui a 10 dias
    E que "helena@ajudanois.edu" usa a avaliação postada
    Quando é postada a avaliação "Outra avaliação" com prazo daqui a 10 dias
    Então a ação na avaliação postada é recusada com a mensagem "A avaliação já foi postada nesta sala"

  Cenário: A coordenação não posta a avaliação
    Dado que "coordenacao@ajudanois.edu" usa a avaliação postada
    Quando é postada a avaliação "Avaliação do monitor" com prazo daqui a 10 dias
    Então a ação na avaliação postada é negada por falta de autorização

  Cenário: Professor de outra sala não posta a avaliação
    Dado que "ricardo@ajudanois.edu" usa a avaliação postada
    Quando é postada a avaliação "Avaliação do monitor" com prazo daqui a 10 dias
    Então a ação na avaliação postada é recusada com a mensagem "Só o professor da sala posta a avaliação"

  Cenário: O prazo não fica no passado
    Dado que "helena@ajudanois.edu" usa a avaliação postada
    Quando é postada a avaliação "Avaliação do monitor" com prazo daqui a -1 dias
    Então a ação na avaliação postada é recusada com a mensagem "O prazo não pode ser anterior a hoje"

  # RN006
  Cenário: O aluno responde sobre cada monitor da sala
    Dado que a avaliação postada da sala está aberta até daqui a 10 dias
    E que "lucas@aluno.edu" usa a avaliação postada
    Quando são respondidas 4 estrelas para "bruno@aluno.edu" e 5 estrelas para "carla@aluno.edu"
    Então a ação na avaliação postada é concluída
    E a avaliação postada tem 2 respostas

  Cenário: O aluno responde sobre todos os monitores
    Dado que a avaliação postada da sala está aberta até daqui a 10 dias
    E que "lucas@aluno.edu" usa a avaliação postada
    Quando são respondidas 4 estrelas só para "bruno@aluno.edu"
    Então a ação na avaliação postada é recusada com a mensagem "Responda sobre cada monitor da sala"

  Cenário: A nota vai de 1 a 5 estrelas
    Dado que a avaliação postada da sala está aberta até daqui a 10 dias
    E que "lucas@aluno.edu" usa a avaliação postada
    Quando são respondidas 6 estrelas para "bruno@aluno.edu" e 5 estrelas para "carla@aluno.edu"
    Então a ação na avaliação postada é recusada com a mensagem "Dê de 1 a 5 estrelas"

  Cenário: Cada aluno responde uma única vez
    Dado que a avaliação postada da sala está aberta até daqui a 10 dias
    E que "lucas@aluno.edu" respondeu 4 estrelas para "bruno@aluno.edu" e 5 estrelas para "carla@aluno.edu"
    E que "lucas@aluno.edu" usa a avaliação postada
    Quando são respondidas 1 estrelas para "bruno@aluno.edu" e 1 estrelas para "carla@aluno.edu"
    Então a ação na avaliação postada é recusada com a mensagem "Você já respondeu sobre o monitor bruno@aluno.edu"

  Cenário: Quem excluiu a resposta não responde de novo
    Dado que a avaliação postada da sala está aberta até daqui a 10 dias
    E que "lucas@aluno.edu" respondeu 4 estrelas para "bruno@aluno.edu" e 5 estrelas para "carla@aluno.edu"
    E que "lucas@aluno.edu" usa a avaliação postada
    E que a resposta sobre "bruno@aluno.edu" foi excluída
    Quando são respondidas 2 estrelas para "bruno@aluno.edu" e 2 estrelas para "carla@aluno.edu"
    Então a ação na avaliação postada é recusada com a mensagem "Você já respondeu sobre o monitor bruno@aluno.edu"

  Cenário: Monitores e professores não respondem
    Dado que a avaliação postada da sala está aberta até daqui a 10 dias
    E que "bruno@aluno.edu" usa a avaliação postada
    Quando são respondidas 5 estrelas para "bruno@aluno.edu" e 5 estrelas para "carla@aluno.edu"
    Então a ação na avaliação postada é recusada com a mensagem "Só os alunos ativos da sala respondem à avaliação"

  # RN005
  Cenário: Depois do prazo a avaliação fica encerrada
    Dado que a avaliação postada da sala está aberta até daqui a -1 dias
    E que "lucas@aluno.edu" usa a avaliação postada
    Quando são respondidas 4 estrelas para "bruno@aluno.edu" e 5 estrelas para "carla@aluno.edu"
    Então a ação na avaliação postada é negada por falta de autorização
    E a avaliação postada está "ENCERRADA"

  # RN007 e RN008
  Cenário: A professora acompanha as respostas sem os autores
    Dado que a avaliação postada da sala está aberta até daqui a 10 dias
    E que "lucas@aluno.edu" respondeu 4 estrelas para "bruno@aluno.edu" e 5 estrelas para "carla@aluno.edu"
    E que "ana@aluno.edu" respondeu 2 estrelas para "bruno@aluno.edu" e 3 estrelas para "carla@aluno.edu"
    E que "helena@ajudanois.edu" usa a avaliação postada
    Quando a avaliação postada é acompanhada
    Então o acompanhamento mostra 2 de 2 alunos que responderam
    E a média de "bruno@aluno.edu" é 3,0 e a de "carla@aluno.edu" é 4,0
    E as 4 respostas aparecem como de "Aluno anônimo"

  Cenário: Respostas excluídas não contam e editadas entram com a nota nova
    Dado que a avaliação postada da sala está aberta até daqui a 10 dias
    E que "lucas@aluno.edu" respondeu 4 estrelas para "bruno@aluno.edu" e 5 estrelas para "carla@aluno.edu"
    E que "ana@aluno.edu" respondeu 2 estrelas para "bruno@aluno.edu" e 3 estrelas para "carla@aluno.edu"
    E que "ana@aluno.edu" usa a avaliação postada
    E que a resposta sobre "carla@aluno.edu" foi excluída
    E que a resposta sobre "bruno@aluno.edu" foi editada para 5 estrelas
    E que "coordenacao@ajudanois.edu" usa a avaliação postada
    Quando a avaliação postada é acompanhada
    Então o acompanhamento mostra 2 de 2 alunos que responderam
    E a média de "bruno@aluno.edu" é 4,5 e a de "carla@aluno.edu" é 5,0

  # RN009
  Cenário: O monitor avaliado não acompanha a avaliação
    Dado que a avaliação postada da sala está aberta até daqui a 10 dias
    E que "bruno@aluno.edu" usa a avaliação postada
    Quando a avaliação postada é acompanhada
    Então a ação na avaliação postada é negada por falta de autorização

  # RN010
  Cenário: Depois do prazo a resposta não é mais editada
    Dado que a avaliação postada da sala está aberta até daqui a 10 dias
    E que "lucas@aluno.edu" respondeu 4 estrelas para "bruno@aluno.edu" e 5 estrelas para "carla@aluno.edu"
    E que o prazo da avaliação postada já passou
    E que "lucas@aluno.edu" usa a avaliação postada
    Quando a resposta sobre "bruno@aluno.edu" é editada para 1 estrelas
    Então a ação na avaliação postada é recusada com a mensagem "A avaliação está encerrada e não recebe mais respostas"

  # RN011
  Cenário: O aluno oculta a própria resposta
    Dado que a avaliação postada da sala está aberta até daqui a 10 dias
    E que "lucas@aluno.edu" respondeu 4 estrelas para "bruno@aluno.edu" e 5 estrelas para "carla@aluno.edu"
    E que "lucas@aluno.edu" usa a avaliação postada
    Quando a resposta sobre "bruno@aluno.edu" é ocultada
    Então a ação na avaliação postada é concluída
    E a resposta sobre "bruno@aluno.edu" está oculta para o aluno
    E a avaliação postada tem 2 respostas

  # RN012
  Cenário: Na sala arquivada a avaliação fica encerrada
    Dado que a avaliação postada da sala está aberta até daqui a 10 dias
    E que a sala da avaliação postada foi arquivada
    E que "lucas@aluno.edu" usa a avaliação postada
    Quando são respondidas 4 estrelas para "bruno@aluno.edu" e 5 estrelas para "carla@aluno.edu"
    Então a ação na avaliação postada é negada por falta de autorização
    E a avaliação postada está "ENCERRADA"

  Cenário: A avaliação encerrada pelo arquivamento não reabre quando a sala é desarquivada
    Dado que a avaliação postada da sala está aberta até daqui a 10 dias
    E que a sala da avaliação postada foi arquivada
    E que a sala da avaliação postada foi desarquivada
    E que "lucas@aluno.edu" usa a avaliação postada
    Quando são respondidas 4 estrelas para "bruno@aluno.edu" e 5 estrelas para "carla@aluno.edu"
    Então a ação na avaliação postada é negada por falta de autorização
    E a avaliação postada está "ENCERRADA"

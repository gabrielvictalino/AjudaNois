# language: pt
Funcionalidade: Atividades
  Para acompanhar o aprendizado dos alunos da sala
  Como professor, monitor ou coordenador
  Quero publicar atividades com questões, pontos, prazo e regras de atraso, e corrigir as entregas,
  e cada aluno quer entregar uma única vez e ver a própria nota

  Contexto:
    Dado que a sala "Algoritmos" está ativa para as atividades, com o professor "helena@ajudanois.edu", o monitor "carla@aluno.edu" e os alunos "lucas@aluno.edu, ana@aluno.edu, bruno@aluno.edu"
    E que o relógio das atividades marca "2026-11-20T10:00"

  # RN001
  Cenário: O professor da sala publica uma atividade
    Dado que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu publico na sala "Algoritmos" a atividade "Lista 03" com prazo "2026-11-25T23:59", regra "aceita atraso com 10% por dia" e as questões:
      | tipo             | enunciado                          | pontos | opcoes              | gabarito |
      | MULTIPLA_ESCOLHA | Qual laço testa a condição no fim? | 2,5    | for; while; do-while | 3        |
      | TEXTO_LONGO      | Explique a diferença               | 7,5    |                     |          |
    Então a atividade aceita a operação
    E a atividade "Lista 03" existe com 2 questões e 10 pontos no total

  Cenário: O monitor alocado na sala publica uma atividade
    Dado que acesso as atividades como aluno "carla@aluno.edu"
    Quando eu publico na sala "Algoritmos" a atividade "Lista 04" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo        | enunciado         | pontos | opcoes | gabarito |
      | TEXTO_CURTO | O que é um laço?  | 10     |        |          |
    Então a atividade aceita a operação

  Cenário: Um aluno da sala não publica atividades
    Dado que acesso as atividades como aluno "lucas@aluno.edu"
    Quando eu publico na sala "Algoritmos" a atividade "Lista 04" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo        | enunciado        | pontos | opcoes | gabarito |
      | TEXTO_CURTO | O que é um laço? | 10     |        |          |
    Então a atividade recusa a operação com a mensagem "Só o monitor, o professor da sala e a coordenação publicam atividades"

  Cenário: Não se publica em sala arquivada
    Dado que a coordenação arquivou a sala das atividades "Algoritmos"
    E que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu publico na sala "Algoritmos" a atividade "Lista 04" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo        | enunciado        | pontos | opcoes | gabarito |
      | TEXTO_CURTO | O que é um laço? | 10     |        |          |
    Então a atividade recusa a operação com a mensagem "A sala está arquivada: não é possível publicar, editar nem excluir atividades"

  Cenário: O prazo da atividade nova precisa ser depois de agora
    Dado que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu publico na sala "Algoritmos" a atividade "Lista 04" com prazo "2026-11-19T23:59", regra "não aceita atraso" e as questões:
      | tipo        | enunciado        | pontos | opcoes | gabarito |
      | TEXTO_CURTO | O que é um laço? | 10     |        |          |
    Então a atividade recusa a operação com a mensagem "O prazo da atividade precisa ser depois de agora"

  # RN002
  Cenário: A atividade precisa de pelo menos uma questão
    Dado que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu publico na sala "Algoritmos" a atividade "Lista vazia" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo | enunciado | pontos | opcoes | gabarito |
    Então a atividade recusa a operação com a mensagem "Inclua pelo menos uma questão na atividade"

  Cenário: Cada questão vale mais que zero pontos
    Dado que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu publico na sala "Algoritmos" a atividade "Lista 04" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo        | enunciado        | pontos | opcoes | gabarito |
      | TEXTO_CURTO | O que é um laço? | 0      |        |          |
    Então a atividade recusa a operação com a mensagem "Cada questão precisa valer mais que zero pontos"

  # RN003
  Cenário: A múltipla escolha tem exatamente uma alternativa correta
    Dado que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu publico na sala "Algoritmos" a atividade "Lista 04" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado    | pontos | opcoes               | gabarito |
      | MULTIPLA_ESCOLHA | Qual o laço? | 5      | for; while; do-while | 1, 3     |
    Então a atividade recusa a operação com a mensagem "Marque exatamente uma alternativa correta na múltipla escolha"

  Cenário: Questão de marcar sem gabarito não é publicada
    Dado que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu publico na sala "Algoritmos" a atividade "Lista 04" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo           | enunciado      | pontos | opcoes      | gabarito |
      | CAIXAS_SELECAO | Quais são laços? | 5    | for; if; while |       |
    Então a atividade recusa a operação com a mensagem "Marque o gabarito das questões de marcar"

  Cenário: Questão de marcar tem pelo menos duas opções
    Dado que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu publico na sala "Algoritmos" a atividade "Lista 04" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado    | pontos | opcoes | gabarito |
      | MULTIPLA_ESCOLHA | Qual o laço? | 5      | for    | 1        |
    Então a atividade recusa a operação com a mensagem "Questões de múltipla escolha e de caixas de seleção têm pelo menos duas opções"

  # RN015
  Cenário: A penalidade por dia exige o percentual de 1 a 100
    Dado que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu publico na sala "Algoritmos" a atividade "Lista 04" com prazo "2026-11-25T23:59", regra "aceita atraso com 120% por dia" e as questões:
      | tipo        | enunciado        | pontos | opcoes | gabarito |
      | TEXTO_CURTO | O que é um laço? | 10     |        |          |
    Então a atividade recusa a operação com a mensagem "O percentual por dia de atraso é um número inteiro de 1 a 100"

  # RN016
  Cenário: O prazo final para atrasos é depois do prazo
    Dado que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu publico na sala "Algoritmos" a atividade "Lista 04" com prazo "2026-11-25T23:59", regra "aceita atraso sem penalidade até 2026-11-24T23:59" e as questões:
      | tipo        | enunciado        | pontos | opcoes | gabarito |
      | TEXTO_CURTO | O que é um laço? | 10     |        |          |
    Então a atividade recusa a operação com a mensagem "O prazo final para atrasos precisa ser depois do prazo da atividade"

  # RN003, RN004 e RN006
  Cenário: A atividade só de marcar sai com a nota na entrega
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes         | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 2      | a; b; c        | 1        |
      | MULTIPLA_ESCOLHA | Q2        | 3      | a; b; c        | 2        |
      | CAIXAS_SELECAO   | Q3        | 5      | a; b; c; d     | 1, 3     |
    E que acesso as atividades como aluno "lucas@aluno.edu"
    Quando eu entrego a atividade "Quiz" respondendo "opções 1 | opções 3 | opções 1, 3"
    Então a atividade aceita a operação
    E a entrega de "lucas@aluno.edu" na atividade "Quiz" está "corrigida"
    E a nota de "lucas@aluno.edu" na atividade "Quiz" é "7,00"

  Cenário: Nas caixas de seleção, só ganha os pontos quem marca exatamente as corretas
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo           | enunciado | pontos | opcoes     | gabarito |
      | CAIXAS_SELECAO | Q1        | 10     | a; b; c; d | 1, 3     |
    E que acesso as atividades como aluno "ana@aluno.edu"
    Quando eu entrego a atividade "Quiz" respondendo "opções 1"
    Então a atividade aceita a operação
    E a nota de "ana@aluno.edu" na atividade "Quiz" é "0,00"

  # RN004
  Cenário: Cada aluno entrega uma única vez
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que "lucas@aluno.edu" entregou a atividade "Quiz" em "2026-11-20T09:00" respondendo "opções 1"
    E que acesso as atividades como aluno "lucas@aluno.edu"
    Quando eu entrego a atividade "Quiz" respondendo "opções 2"
    Então a atividade recusa a operação com a mensagem "Você já entregou esta atividade"

  Cenário: A entrega responde todas as questões
    Dado que existe na sala "Algoritmos" a atividade "Lista 03" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 5      | a; b; c | 1        |
      | TEXTO_LONGO      | Q2        | 5      |         |          |
    E que acesso as atividades como aluno "lucas@aluno.edu"
    Quando eu entrego a atividade "Lista 03" respondendo "opções 1 | texto:  "
    Então a atividade recusa a operação com a mensagem "Responda a questão 2"

  Cenário: Quem não é aluno da sala não entrega
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que acesso as atividades como aluno "maria@aluno.edu"
    Quando eu entrego a atividade "Quiz" respondendo "opções 1"
    Então a atividade recusa a operação com a mensagem "Somente os alunos da sala entregam a atividade"

  Cenário: A questão de PDF recebe só PDF
    Dado que existe na sala "Algoritmos" a atividade "Projeto" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo      | enunciado        | pontos | opcoes | gabarito |
      | ENVIO_PDF | Envie o relatório | 10    |        |          |
    E que acesso as atividades como aluno "lucas@aluno.edu"
    Quando eu entrego a atividade "Projeto" respondendo "arquivo: notas.txt"
    Então a atividade recusa a operação com a mensagem "O arquivo enviado precisa ser um PDF"

  Cenário: A entrega que já chega com pontos é recusada
    Dado que existe na sala "Algoritmos" a atividade "Lista 03" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo        | enunciado | pontos | opcoes | gabarito |
      | TEXTO_LONGO | Q1        | 10     |        |          |
    E que acesso as atividades como aluno "lucas@aluno.edu"
    Quando eu envio direto a entrega da atividade "Lista 03" respondendo "texto: Minha resposta" já com "10" pontos em cada questão
    Então a atividade recusa a operação com a mensagem "As respostas não conferem com as questões da atividade"

  Cenário: A entrega enviada direto também responde todas as questões
    Dado que existe na sala "Algoritmos" a atividade "Lista 03" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 5      | a; b; c | 1        |
      | TEXTO_LONGO      | Q2        | 5      |         |          |
    E que acesso as atividades como aluno "lucas@aluno.edu"
    Quando eu envio direto a entrega da atividade "Lista 03" respondendo "opções 1"
    Então a atividade recusa a operação com a mensagem "Responda todas as questões da atividade"


  # RN005
  Cenário: Sem aceitar atraso, a entrega depois do prazo é bloqueada
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que o relógio das atividades marca "2026-11-26T08:00"
    E que acesso as atividades como aluno "bruno@aluno.edu"
    Quando eu entrego a atividade "Quiz" respondendo "opções 1"
    Então a atividade recusa a operação com a mensagem "O prazo da atividade terminou"

  # RN005 e RN015
  Cenário: A entrega 1 hora depois do prazo conta 1 dia de atraso
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "aceita atraso com 10% por dia" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 9      | a; b; c | 1        |
      | MULTIPLA_ESCOLHA | Q2        | 1      | a; b; c | 1        |
    E que o relógio das atividades marca "2026-11-26T00:59"
    E que acesso as atividades como aluno "ana@aluno.edu"
    Quando eu entrego a atividade "Quiz" respondendo "opções 1 | opções 2"
    Então a atividade aceita a operação
    E a entrega de "ana@aluno.edu" na atividade "Quiz" é atrasada
    E a nota de "ana@aluno.edu" na atividade "Quiz" é "8,10", com desconto de "0,90"

  Cenário: Dois dias de atraso com 10% por dia
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "aceita atraso com 10% por dia" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 9      | a; b; c | 1        |
      | MULTIPLA_ESCOLHA | Q2        | 1      | a; b; c | 1        |
    E que "ana@aluno.edu" entregou a atividade "Quiz" em "2026-11-27T12:00" respondendo "opções 1 | opções 2"
    Então a nota de "ana@aluno.edu" na atividade "Quiz" é "7,20", com desconto de "1,80"

  Cenário: A nota máxima limita só quem passaria dela
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "aceita atraso com nota máxima 8,0" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 6,5    | a; b; c | 1        |
      | MULTIPLA_ESCOLHA | Q2        | 2,5    | a; b; c | 1        |
      | MULTIPLA_ESCOLHA | Q3        | 1      | a; b; c | 1        |
    E que "ana@aluno.edu" entregou a atividade "Quiz" em "2026-11-28T12:00" respondendo "opções 1 | opções 1 | opções 2"
    E que "bruno@aluno.edu" entregou a atividade "Quiz" em "2026-11-28T12:00" respondendo "opções 1 | opções 2 | opções 2"
    Então a nota de "ana@aluno.edu" na atividade "Quiz" é "8,00", com desconto de "1,00"
    E a nota de "bruno@aluno.edu" na atividade "Quiz" é "6,50", com desconto de "0,00"

  # RN016
  Cenário: Depois do prazo final, nenhuma entrega é recebida
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "aceita atraso sem penalidade até 2026-11-30T23:59" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que o relógio das atividades marca "2026-12-01T08:00"
    E que acesso as atividades como aluno "bruno@aluno.edu"
    Quando eu entrego a atividade "Quiz" respondendo "opções 1"
    Então a atividade recusa a operação com a mensagem "O prazo final para entregas atrasadas terminou"

  # RN007
  Cenário: A atividade com questão escrita espera a correção manual
    Dado que existe na sala "Algoritmos" a atividade "Lista 03" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes              | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 2,5    | for; while; do-while | 3       |
      | TEXTO_LONGO      | Q2        | 7,5    |                     |          |
    E que acesso as atividades como aluno "lucas@aluno.edu"
    Quando eu entrego a atividade "Lista 03" respondendo "opções 3 | texto: O while testa antes"
    Então a atividade aceita a operação
    E a entrega de "lucas@aluno.edu" na atividade "Lista 03" está "aguardando correção"
    E a entrega de "lucas@aluno.edu" na atividade "Lista 03" ainda não tem nota

  Cenário: O professor corrige a questão escrita e a nota sai
    Dado que existe na sala "Algoritmos" a atividade "Lista 03" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes              | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 2,5    | for; while; do-while | 3       |
      | TEXTO_LONGO      | Q2        | 7,5    |                     |          |
    E que "lucas@aluno.edu" entregou a atividade "Lista 03" em "2026-11-20T09:00" respondendo "opções 3 | texto: O while testa antes"
    E que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu corrijo a entrega de "lucas@aluno.edu" na atividade "Lista 03" com "6" pontos na questão 2 e o comentário "Faltou a condição de parada"
    Então a atividade aceita a operação
    E a entrega de "lucas@aluno.edu" na atividade "Lista 03" está "corrigida"
    E a nota de "lucas@aluno.edu" na atividade "Lista 03" é "8,50"

  Cenário: Os pontos da questão vão de zero até o valor dela
    Dado que existe na sala "Algoritmos" a atividade "Lista 03" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes              | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 2,5    | for; while; do-while | 3       |
      | TEXTO_LONGO      | Q2        | 7,5    |                     |          |
    E que "lucas@aluno.edu" entregou a atividade "Lista 03" em "2026-11-20T09:00" respondendo "opções 3 | texto: O while testa antes"
    E que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu corrijo a entrega de "lucas@aluno.edu" na atividade "Lista 03" com "8" pontos na questão 2 e o comentário ""
    Então a atividade recusa a operação com a mensagem "Os pontos da questão 2 vão de 0 a 7,5"

  Cenário: As questões de marcar não recebem pontos à mão
    Dado que existe na sala "Algoritmos" a atividade "Lista 03" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes              | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 2,5    | for; while; do-while | 3       |
      | TEXTO_LONGO      | Q2        | 7,5    |                     |          |
    E que "lucas@aluno.edu" entregou a atividade "Lista 03" em "2026-11-20T09:00" respondendo "opções 1 | texto: O while testa antes"
    E que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu corrijo a entrega de "lucas@aluno.edu" na atividade "Lista 03" com "2,5" pontos na questão 1 e o comentário ""
    Então a atividade recusa a operação com a mensagem "A questão 1 é corrigida pelo gabarito"

  Cenário: Um aluno não corrige entregas
    Dado que existe na sala "Algoritmos" a atividade "Lista 03" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo        | enunciado | pontos | opcoes | gabarito |
      | TEXTO_LONGO | Q1        | 10     |        |          |
    E que "lucas@aluno.edu" entregou a atividade "Lista 03" em "2026-11-20T09:00" respondendo "texto: Resposta"
    E que acesso as atividades como aluno "ana@aluno.edu"
    Quando eu corrijo a entrega de "lucas@aluno.edu" na atividade "Lista 03" com "10" pontos na questão 1 e o comentário ""
    Então a atividade recusa a operação por falta de autorização

  # RN008
  Cenário: A revisão que muda a nota avisa o aluno
    Dado que existe na sala "Algoritmos" a atividade "Lista 03" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes              | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 2,5    | for; while; do-while | 3       |
      | TEXTO_LONGO      | Q2        | 7,5    |                     |          |
    E que "lucas@aluno.edu" entregou a atividade "Lista 03" em "2026-11-20T09:00" respondendo "opções 3 | texto: O while testa antes"
    E que a entrega de "lucas@aluno.edu" na atividade "Lista 03" foi corrigida com "6" pontos na questão 2
    E que acesso as atividades como monitor "carla@aluno.edu"
    Quando eu corrijo a entrega de "lucas@aluno.edu" na atividade "Lista 03" com "7" pontos na questão 2 e o comentário "Revisei a questão 2"
    Então a atividade aceita a operação
    E a nota de "lucas@aluno.edu" na atividade "Lista 03" é "9,50"

  # RN009
  Cenário: Depois da primeira entrega, os pontos não mudam
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que "lucas@aluno.edu" entregou a atividade "Quiz" em "2026-11-20T09:00" respondendo "opções 1"
    E que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu altero os pontos da questão 1 da atividade "Quiz" para "5"
    Então a atividade recusa a operação com a mensagem "Depois da primeira entrega, as questões, os pontos e o gabarito não mudam"

  Cenário: Depois da primeira entrega, o título continua editável
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que "lucas@aluno.edu" entregou a atividade "Quiz" em "2026-11-20T09:00" respondendo "opções 1"
    E que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu altero o título da atividade "Quiz" para "Quiz de laços"
    Então a atividade aceita a operação
    E a atividade "Quiz de laços" existe com 1 questões e 10 pontos no total

  Cenário: Sem entregas, as questões podem mudar
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que acesso as atividades como monitor "carla@aluno.edu"
    Quando eu altero os pontos da questão 1 da atividade "Quiz" para "5"
    Então a atividade aceita a operação
    E a atividade "Quiz" existe com 1 questões e 5 pontos no total

  # RN010 e RN018
  Cenário: Quem não entregou fica "Não entregue" depois do prazo
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    Quando o relógio das atividades marca "2026-11-26T08:00"
    Então a entrega de "bruno@aluno.edu" na atividade "Quiz" está "não entregue"
    E a entrega de "bruno@aluno.edu" na atividade "Quiz" ainda não tem nota

  Cenário: Prorrogar o prazo desfaz o atraso e devolve a pendência
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "aceita atraso com 10% por dia" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que "ana@aluno.edu" entregou a atividade "Quiz" em "2026-11-26T08:00" respondendo "opções 1"
    E que o relógio das atividades marca "2026-11-26T10:00"
    E que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu altero o prazo da atividade "Quiz" para "2026-11-28T23:59"
    Então a atividade aceita a operação
    E a entrega de "ana@aluno.edu" na atividade "Quiz" não é atrasada
    E a nota de "ana@aluno.edu" na atividade "Quiz" é "10,00", com desconto de "0,00"
    E a entrega de "bruno@aluno.edu" na atividade "Quiz" está "pendente"

  Cenário: O novo prazo é pelo menos 1 hora depois de agora
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu altero o prazo da atividade "Quiz" para "2026-11-20T10:30"
    Então a atividade recusa a operação com a mensagem "O novo prazo precisa ser pelo menos 1 hora depois de agora"

  # RN017
  Cenário: Com entrega atrasada, as regras de atraso ficam bloqueadas
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "aceita atraso com 10% por dia até 2026-11-30T23:59" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que "ana@aluno.edu" entregou a atividade "Quiz" em "2026-11-26T08:00" respondendo "opções 1"
    E que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu altero a regra de atraso da atividade "Quiz" para "aceita atraso sem penalidade até 2026-11-30T23:59"
    Então a atividade recusa a operação com a mensagem "As regras de atraso não mudam depois da primeira entrega atrasada"

  Cenário: Com entrega atrasada, o prazo final ainda pode ser prorrogado
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "aceita atraso com 10% por dia até 2026-11-30T23:59" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que "ana@aluno.edu" entregou a atividade "Quiz" em "2026-11-26T08:00" respondendo "opções 1"
    E que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu altero a regra de atraso da atividade "Quiz" para "aceita atraso com 10% por dia até 2026-12-05T23:59"
    Então a atividade aceita a operação

  # RN011
  Cenário: A atividade sem entregas é excluída
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu excluo a atividade "Quiz"
    Então a atividade aceita a operação
    E a atividade "Quiz" não existe mais

  Cenário: A atividade com entregas não é excluída
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que "lucas@aluno.edu" entregou a atividade "Quiz" em "2026-11-20T09:00" respondendo "opções 1"
    E que acesso as atividades como professor "helena@ajudanois.edu"
    Quando eu excluo a atividade "Quiz"
    Então a atividade recusa a operação com a mensagem "A atividade já tem entregas e não pode ser excluída"

  # RN013
  Cenário: O aluno não vê a entrega de um colega
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que "ana@aluno.edu" entregou a atividade "Quiz" em "2026-11-20T09:00" respondendo "opções 1"
    E que acesso as atividades como aluno "lucas@aluno.edu"
    Quando eu abro a entrega de "ana@aluno.edu" na atividade "Quiz"
    Então a atividade recusa a operação por falta de autorização

  Cenário: O aluno vê a própria entrega
    Dado que existe na sala "Algoritmos" a atividade "Quiz" com prazo "2026-11-25T23:59", regra "não aceita atraso" e as questões:
      | tipo             | enunciado | pontos | opcoes  | gabarito |
      | MULTIPLA_ESCOLHA | Q1        | 10     | a; b; c | 1        |
    E que "ana@aluno.edu" entregou a atividade "Quiz" em "2026-11-20T09:00" respondendo "opções 1"
    E que acesso as atividades como aluno "ana@aluno.edu"
    Quando eu abro a entrega de "ana@aluno.edu" na atividade "Quiz"
    Então a atividade aceita a operação

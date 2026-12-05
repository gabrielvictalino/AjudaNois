# language: pt
Funcionalidade: Histórico acadêmico (F03 - Executar processo seletivo)
  Para poder me inscrever nos processos seletivos de monitoria
  Como aluno
  Quero enviar o PDF do meu histórico a cada semestre e conferir as disciplinas aprovadas

  Contexto:
    Dado que sou o aluno "lucas@aluno.edu" com a matrícula "2024100010"
    E que hoje é "2026-09-15"

  Cenário: Envio no formato atual extrai só as disciplinas aprovadas e aguarda conferência (RN004, RN005)
    Dado que o PDF enviado tem o texto:
      """
      UNIVERSIDADE AJUDANOIS
      HISTÓRICO ACADÊMICO
      Matrícula: 2024100010
      Código Disciplina Média Situação
      2024.1 00008 ALGORITMOS E ESTRUTURA DE DADOS 7,86 Aprovado
      2024.1 00030 CÁLCULO I 4,20 Reprovado
      2024.2 00031 CÁLCULO II 8,50 Aprovado
      2025.1 00040 BANCO DE DADOS 0,00 Trancado
      """
    Quando eu envio o histórico
    Então o envio aguarda a minha conferência com as disciplinas:
      | codigo | nome                            | media |
      | 00008  | ALGORITMOS E ESTRUTURA DE DADOS | 7.86  |
      | 00031  | CÁLCULO II                      | 8.50  |
    E eu ainda não tenho histórico válido no semestre atual

  Cenário: Envio no formato anterior também é reconhecido (RN002)
    Dado que o PDF enviado tem o texto:
      """
      HISTORICO ESCOLAR
      MATRICULA 2024100010
      DISCIPLINAS CURSADAS
      2023.2 | 00008 | ALGORITMOS E ESTRUTURA DE DADOS | 7.86 | APR
      2023.2 | 00030 | CALCULO I | 4.20 | REP
      """
    Quando eu envio o histórico
    Então o envio aguarda a minha conferência com as disciplinas:
      | codigo | nome                            | media |
      | 00008  | ALGORITMOS E ESTRUTURA DE DADOS | 7.86  |
    E o formato reconhecido é "Histórico escolar (modelo anterior)"

  Cenário: Envio no modelo com período e série também é reconhecido (RN002, RN004)
    Dado que o PDF enviado tem o texto:
      """
      Histórico
      Dados do Aluno:
      Matrícula: 2024100010 Ingresso em: 19/02/2024 por ENEM
      Índice de Rendimento: 7,90
      Disciplinas:
      Período Série Disciplina Créditos CH Média Situação
      1/2024 1 00005 - PROJETO 1 1 60 8.75 Aprovado
      1/2024 1 00030 - CÁLCULO I 1 60 4.20 Reprovado
      2/2025 3 00008 - ALGORITMOS E ESTRUTURA DE DADOS 1 60 7.86 Aprovado
      2/2026 5 00025 - TEORIA DOS GRAFOS 1 60 - Matriculado
      - - 6 00026 - APRENDIZADO DE MÁQUINA 1 60 - Pendente
      """
    Quando eu envio o histórico
    Então o envio aguarda a minha conferência com as disciplinas:
      | codigo | nome                            | media |
      | 00005  | PROJETO 1                       | 8.75  |
      | 00008  | ALGORITMOS E ESTRUTURA DE DADOS | 7.86  |
    E o formato reconhecido é "Histórico (modelo com período e série)"

  Cenário: Confirmar a extração faz o histórico valer no semestre (RN001, RN005)
    Dado que enviei um histórico com a disciplina "00008" "ALGORITMOS E ESTRUTURA DE DADOS" e média "7,86"
    Quando eu confirmo as disciplinas extraídas
    Então eu tenho histórico válido no semestre atual
    E a minha média na disciplina "00008" é "7.86"

  Cenário: Histórico de um semestre que terminou deixa de valer (RN001)
    Dado que enviei um histórico com a disciplina "00008" "ALGORITMOS E ESTRUTURA DE DADOS" e média "7,86"
    E eu confirmo as disciplinas extraídas
    Quando o semestre muda e hoje passa a ser "2027-01-01"
    Então eu ainda não tenho histórico válido no semestre atual

  Cenário: Envio de um semestre que terminou não pode ser confirmado (RN001)
    Dado que enviei um histórico com a disciplina "00008" "ALGORITMOS E ESTRUTURA DE DADOS" e média "7,86"
    E que hoje passa a ser "2027-01-01"
    Quando eu confirmo as disciplinas extraídas
    Então a ação é recusada com a mensagem "O histórico foi enviado no semestre 2026.2, que já terminou: envie o histórico de novo"

  Cenário: Reenvio no mesmo semestre substitui o anterior só depois de confirmado (RN006)
    Dado que enviei um histórico com a disciplina "00008" "ALGORITMOS E ESTRUTURA DE DADOS" e média "7,86"
    E eu confirmo as disciplinas extraídas
    E que enviei um histórico com a disciplina "00031" "CÁLCULO II" e média "8,50"
    Então a minha média na disciplina "00008" é "7.86"
    Quando eu confirmo as disciplinas extraídas
    Então a minha média na disciplina "00031" é "8.50"
    E eu não tenho média na disciplina "00008"

  Cenário: Descartar o envio mantém o histórico confirmado (RN005)
    Dado que enviei um histórico com a disciplina "00008" "ALGORITMOS E ESTRUTURA DE DADOS" e média "7,86"
    E eu confirmo as disciplinas extraídas
    E que enviei um histórico com a disciplina "00031" "CÁLCULO II" e média "8,50"
    Quando eu descarto o envio
    Então não há envio aguardando a minha conferência
    E a minha média na disciplina "00008" é "7.86"

  Cenário: Matrícula diferente é recusada (RN003)
    Dado que o PDF enviado tem o texto:
      """
      HISTÓRICO ACADÊMICO
      Matrícula: 2024999999
      Código Disciplina Média Situação
      00008 ALGORITMOS E ESTRUTURA DE DADOS 7,86 Aprovado
      """
    Quando eu envio o histórico
    Então a ação é recusada com a mensagem "O histórico é da matrícula 2024999999, mas a sua matrícula é 2024100010"

  Cenário: Nenhuma disciplina aprovada é recusada (RN004)
    Dado que o PDF enviado tem o texto:
      """
      HISTÓRICO ACADÊMICO
      Matrícula: 2024100010
      Código Disciplina Média Situação
      00030 CÁLCULO I 4,20 Reprovado
      """
    Quando eu envio o histórico
    Então a ação é recusada com a mensagem "Nenhuma disciplina aprovada foi encontrada no histórico"

  Cenário: Arquivo sem a seção de disciplinas é recusado (RN002)
    Dado que o PDF enviado tem o texto:
      """
      DECLARAÇÃO DE MATRÍCULA
      Declaramos que o aluno está matriculado no semestre 2026.2.
      """
    Quando eu envio o histórico
    Então a ação é recusada com a mensagem "O PDF não tem a seção de disciplinas no formato do histórico emitido pela instituição"

  Cenário: PDF digitalizado, sem texto selecionável, é recusado (RN002)
    Dado que o PDF enviado não tem texto
    Quando eu envio o histórico
    Então a ação é recusada com a mensagem "O PDF não tem texto selecionável: envie o histórico emitido pela instituição, não uma foto ou digitalização"

  Cenário: Só o aluno envia histórico
    Dado que sou o professor "helena@ajudanois.edu"
    Quando eu envio o histórico
    Então a ação é recusada por falta de autorização

  Cenário: Confirmar sem nada enviado é recusado (RN005)
    Quando eu confirmo as disciplinas extraídas
    Então a ação é recusada com a mensagem "Você ainda não enviou o histórico acadêmico"

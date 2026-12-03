# language: pt
Funcionalidade: Relatório de monitoria
  Para contar ao professor e à coordenação como vai a monitoria de uma sala
  Como monitor da sala
  Quero escrever relatórios, salvar o rascunho, enviar e excluir,
  e que só o professor da sala e a coordenação os leiam

  Contexto:
    Dado que a sala "Algoritmos · Turma A" tem o professor "helena@ajudanois.edu" e o monitor "bruno@aluno.edu"
    E que a sala "Cálculo · Turma B" tem o professor "ricardo@ajudanois.edu" e o monitor "ana@aluno.edu"

  # RN001 e RN006
  Cenário: O monitor salva um rascunho
    Dado que sou o aluno "bruno@aluno.edu"
    Quando eu escrevo o relatório "Relatório de outubro" da sala "Algoritmos · Turma A" de "2025-10-01" a "2025-10-31"
    Então a ação no relatório é concluída
    E o relatório "Relatório de outubro" está na situação "RASCUNHO", escrito por "bruno@aluno.edu"

  # RN001
  Cenário: O monitor não escreve relatórios de salas em que não é monitor
    Dado que sou o aluno "bruno@aluno.edu"
    Quando eu escrevo o relatório "Relatório de outubro" da sala "Cálculo · Turma B" de "2025-10-01" a "2025-10-31"
    Então a ação no relatório é recusada com a mensagem "Você só escreve relatórios das salas ativas em que é monitor"

  Cenário: Professores não escrevem relatórios
    Dado que sou o professor "helena@ajudanois.edu"
    Quando eu escrevo o relatório "Relatório de outubro" da sala "Algoritmos · Turma A" de "2025-10-01" a "2025-10-31"
    Então a ação no relatório é recusada por falta de autorização

  Cenário: Alunos que não são monitores não escrevem relatórios
    Dado que sou o aluno "lucas@aluno.edu"
    Quando eu escrevo o relatório "Relatório de outubro" da sala "Algoritmos · Turma A" de "2025-10-01" a "2025-10-31"
    Então a ação no relatório é recusada por falta de autorização

  Cenário: O relatório é sempre de quem o escreve
    Dado que sou o aluno "bruno@aluno.edu"
    Quando eu escrevo o relatório "Relatório de outubro" da sala "Algoritmos · Turma A" em nome de "ana@aluno.edu"
    Então a ação no relatório é recusada com a mensagem "O relatório é sempre de quem o escreve"

  Cenário: A sala do relatório não pode ser trocada
    Dado que o monitor "bruno@aluno.edu" escreveu o rascunho "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que sou o aluno "bruno@aluno.edu"
    Quando eu troco a sala do relatório "Relatório de outubro" para "Cálculo · Turma B"
    Então a ação no relatório é recusada com a mensagem "A sala do relatório não pode ser trocada"

  # RN003
  Cenário: O título tem no máximo 100 caracteres
    Dado que sou o aluno "bruno@aluno.edu"
    Quando eu escrevo um relatório da sala "Algoritmos · Turma A" com um título de 101 caracteres
    Então a ação no relatório é recusada com a mensagem "O título do relatório tem no máximo 100 caracteres"

  Cenário: O texto tem no máximo 5.000 caracteres
    Dado que sou o aluno "bruno@aluno.edu"
    Quando eu escrevo um relatório da sala "Algoritmos · Turma A" com um texto de 5001 caracteres
    Então a ação no relatório é recusada com a mensagem "O texto do relatório tem no máximo 5000 caracteres"

  Cenário: O monitor anexa até 3 arquivos PDF ou imagem
    Dado que sou o aluno "bruno@aluno.edu"
    Quando eu escrevo o relatório "Relatório com anexos" da sala "Algoritmos · Turma A" com 3 anexos do tipo "application/pdf"
    Então a ação no relatório é concluída
    E o relatório "Relatório com anexos" tem 3 anexos

  Cenário: O relatório tem no máximo 3 anexos
    Dado que sou o aluno "bruno@aluno.edu"
    Quando eu escrevo o relatório "Relatório com anexos" da sala "Algoritmos · Turma A" com 4 anexos do tipo "image/png"
    Então a ação no relatório é recusada com a mensagem "O relatório tem no máximo 3 anexos"

  Cenário: O anexo é um PDF ou uma imagem
    Dado que sou o aluno "bruno@aluno.edu"
    Quando eu escrevo o relatório "Relatório com anexos" da sala "Algoritmos · Turma A" com 1 anexos do tipo "application/msword"
    Então a ação no relatório é recusada com a mensagem "O anexo do relatório deve ser um PDF ou uma imagem"

  Cenário: O título é obrigatório
    Dado que sou o aluno "bruno@aluno.edu"
    Quando eu escrevo o relatório "  " da sala "Algoritmos · Turma A" de "2025-10-01" a "2025-10-31"
    Então a ação no relatório é recusada com a mensagem "Informe o título do relatório"

  # RN004
  Cenário: O início do período não pode ser depois do fim
    Dado que sou o aluno "bruno@aluno.edu"
    Quando eu escrevo o relatório "Relatório de outubro" da sala "Algoritmos · Turma A" de "2025-10-31" a "2025-10-01"
    Então a ação no relatório é recusada com a mensagem "A data de início do período não pode ser depois da data de fim"

  Cenário: O fim do período não pode estar no futuro
    Dado que sou o aluno "bruno@aluno.edu"
    Quando eu escrevo o relatório "Relatório da semana" da sala "Algoritmos · Turma A" terminando amanhã
    Então a ação no relatório é recusada com a mensagem "A data de fim do período não pode estar no futuro"

  # RN004 e RN005
  Cenário: O monitor escreve vários relatórios da mesma sala, com períodos sobrepostos
    Dado que sou o aluno "bruno@aluno.edu"
    Quando eu escrevo o relatório "Relatório de outubro" da sala "Algoritmos · Turma A" de "2025-10-01" a "2025-10-31"
    E eu escrevo o relatório "Relatório do semestre" da sala "Algoritmos · Turma A" de "2025-08-01" a "2025-12-15"
    Então a ação no relatório é concluída
    E existem 2 relatórios da sala "Algoritmos · Turma A"

  # RN006
  Cenário: O rascunho só é visto pelo autor
    Dado que o monitor "bruno@aluno.edu" escreveu o rascunho "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que sou o professor "helena@ajudanois.edu"
    Quando eu leio o relatório "Relatório de outubro"
    Então a ação no relatório é recusada por falta de autorização

  Cenário: O autor edita o rascunho
    Dado que o monitor "bruno@aluno.edu" escreveu o rascunho "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que sou o aluno "bruno@aluno.edu"
    Quando eu troco o título do relatório "Relatório de outubro" para "Relatório de outubro (final)"
    Então a ação no relatório é concluída
    E o relatório "Relatório de outubro (final)" está na situação "RASCUNHO", escrito por "bruno@aluno.edu"

  Cenário: O rascunho excluído some sem deixar registro
    Dado que o monitor "bruno@aluno.edu" escreveu o rascunho "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que sou o aluno "bruno@aluno.edu"
    Quando eu excluo o relatório "Relatório de outubro"
    Então a ação no relatório é concluída
    E existem 0 relatórios da sala "Algoritmos · Turma A"

  # RN007 e RN002
  Cenário: O monitor envia o relatório e o professor da sala passa a lê-lo
    Dado que o monitor "bruno@aluno.edu" escreveu o rascunho "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que sou o aluno "bruno@aluno.edu"
    Quando eu envio o relatório "Relatório de outubro"
    Então a ação no relatório é concluída
    E o relatório "Relatório de outubro" está na situação "ENVIADO", com a data do envio
    Dado que sou o professor "helena@ajudanois.edu"
    Quando eu leio o relatório "Relatório de outubro"
    Então a ação no relatório é concluída

  Cenário: O relatório enviado não pode mais ser editado
    Dado que o monitor "bruno@aluno.edu" enviou o relatório "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que sou o aluno "bruno@aluno.edu"
    Quando eu troco o título do relatório "Relatório de outubro" para "Outro título"
    Então a ação no relatório é recusada por falta de autorização

  Cenário: O relatório enviado não é enviado de novo
    Dado que o monitor "bruno@aluno.edu" enviou o relatório "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que sou o aluno "bruno@aluno.edu"
    Quando eu envio o relatório "Relatório de outubro"
    Então a ação no relatório é recusada por falta de autorização

  # RN002
  Cenário: A coordenação lê os relatórios de todas as salas
    Dado que o monitor "bruno@aluno.edu" enviou o relatório "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que sou da coordenação
    Quando eu leio o relatório "Relatório de outubro"
    Então a ação no relatório é concluída

  Cenário: O professor de outra sala não lê o relatório
    Dado que o monitor "bruno@aluno.edu" enviou o relatório "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que sou o professor "ricardo@ajudanois.edu"
    Quando eu leio o relatório "Relatório de outubro"
    Então a ação no relatório é recusada por falta de autorização

  Cenário: Outro monitor não lê o relatório
    Dado que o monitor "bruno@aluno.edu" enviou o relatório "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que sou o aluno "ana@aluno.edu"
    Quando eu leio o relatório "Relatório de outubro"
    Então a ação no relatório é recusada por falta de autorização

  # RN008
  Cenário: O monitor exclui o relatório enviado, que fica só como excluído
    Dado que o monitor "bruno@aluno.edu" enviou o relatório "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que sou o aluno "bruno@aluno.edu"
    Quando eu excluo o relatório "Relatório de outubro"
    Então a ação no relatório é concluída
    E o relatório "Relatório de outubro" está na situação "EXCLUIDO", com a data da exclusão
    E existem 1 relatórios da sala "Algoritmos · Turma A"
    Dado que sou o professor "helena@ajudanois.edu"
    Então o relatório "Relatório de outubro" aparece para mim só como excluído

  Cenário: O professor não exclui o relatório
    Dado que o monitor "bruno@aluno.edu" enviou o relatório "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que sou o professor "helena@ajudanois.edu"
    Quando eu excluo o relatório "Relatório de outubro"
    Então a ação no relatório é recusada por falta de autorização

  Cenário: A exclusão não pode ser desfeita nem repetida
    Dado que o monitor "bruno@aluno.edu" enviou o relatório "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que sou o aluno "bruno@aluno.edu"
    Quando eu excluo o relatório "Relatório de outubro"
    E eu excluo o relatório "Relatório de outubro"
    Então a ação no relatório é recusada por falta de autorização

  # RN009
  Cenário: Na sala arquivada, o monitor não envia o rascunho nem cria relatórios
    Dado que o monitor "bruno@aluno.edu" escreveu o rascunho "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que a sala "Algoritmos · Turma A" dos relatórios foi arquivada
    E que sou o aluno "bruno@aluno.edu"
    Quando eu envio o relatório "Relatório de outubro"
    Então a ação no relatório é recusada com a mensagem "Você não é mais monitor desta sala ativa: o rascunho não pode ser enviado"
    Quando eu escrevo o relatório "Relatório de novembro" da sala "Algoritmos · Turma A" de "2025-11-01" a "2025-11-30"
    Então a ação no relatório é recusada por falta de autorização

  Cenário: Quem deixou de ser monitor continua lendo os relatórios enviados
    Dado que o monitor "bruno@aluno.edu" enviou o relatório "Relatório de outubro" da sala "Algoritmos · Turma A"
    E que "bruno@aluno.edu" deixou de ser monitor da sala "Algoritmos · Turma A"
    E que sou o aluno "bruno@aluno.edu"
    Quando eu leio o relatório "Relatório de outubro"
    Então a ação no relatório é concluída

  Cenário: Relatório inexistente
    Dado que sou o aluno "bruno@aluno.edu"
    Quando eu envio o relatório de identificador "99"
    Então a ação no relatório é recusada com a mensagem "Não existe relatório de monitoria com o identificador 99"

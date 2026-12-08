# language: pt
Funcionalidade: Inscrição no processo seletivo (F03)
  Para concorrer a uma vaga de monitor
  Como aluno
  Quero ver os processos abertos, me inscrever respondendo ao formulário, acompanhar e cancelar a inscrição

  Contexto:
    Dado que a matéria de código "00008" tem a professora "helena@ajudanois.edu"
    E que a matéria de código "00030" tem a professora "helena@ajudanois.edu"
    E que o calendário da inscrição está em "2027-02-10"
    E que existe o processo "Seleção de Algoritmos" da matéria "00008" com inscrições de "2027-02-01" a "2027-02-20"
    E que existe o processo "Seleção de Cálculo" da matéria "00030" com inscrições de "2027-02-01" a "2027-02-20"
    E que "lucas@aluno.edu" tem o histórico deste semestre com a disciplina "00008" e média "7.86"
    E que "lucas@aluno.edu" tem também a disciplina "00030" com média "8.00"
    E que "ana@aluno.edu" tem o histórico deste semestre com a disciplina "00008" e média "6.50"

  Cenário: Aluno se inscreve respondendo às perguntas obrigatórias (RN008, RN010)
    Dado que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" respondendo "Gosto de ensinar" à primeira pergunta
    Então a inscrição de "lucas@aluno.edu" no processo "Seleção de Algoritmos" está "INSCRITA"
    E a inscrição de "lucas@aluno.edu" no processo "Seleção de Algoritmos" responde a versão 1 do formulário

  Cenário: Professor não se inscreve (RN008)
    Dado que o usuário logado é "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" respondendo "Gosto de ensinar" à primeira pergunta
    Então a operação é recusada por falta de autorização

  Cenário: As inscrições já estão abertas antes da data de início (RN008; F02, RN003)
    Dado que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    E que o calendário da inscrição está em "2027-01-31"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" respondendo "Gosto de ensinar" à primeira pergunta
    Então a inscrição de "lucas@aluno.edu" no processo "Seleção de Algoritmos" está "INSCRITA"

  Cenário: Depois do prazo não há inscrição (RN008; F02, RN003)
    Dado que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    E que o calendário da inscrição está em "2027-02-21"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" respondendo "Gosto de ensinar" à primeira pergunta
    Então a operação é recusada com a mensagem "As inscrições deste processo não estão abertas"

  Cenário: Com as inscrições finalizadas pela professora não há inscrição (RN008; F02, RN003)
    Dado que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    E que a professora finalizou as inscrições do processo "Seleção de Algoritmos"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" respondendo "Gosto de ensinar" à primeira pergunta
    Então a operação é recusada com a mensagem "As inscrições deste processo não estão abertas"

  Cenário: Sem histórico do semestre atual não há inscrição (RN001, RN008)
    Dado que o usuário logado é "bruno@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" respondendo "Gosto de ensinar" à primeira pergunta
    Então a operação é recusada com a mensagem "Envie o histórico acadêmico deste semestre antes de se inscrever"

  Cenário: A matéria precisa estar entre as disciplinas aprovadas (RN008)
    Dado que o usuário logado é "ana@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Cálculo" respondendo "Gosto de ensinar" à primeira pergunta
    Então a operação é recusada com a mensagem "Você precisa ter sido aprovado na matéria 00030 para se inscrever"

  Cenário: Média abaixo da nota mínima (RN008)
    Dado que o processo "Seleção de Algoritmos" exige a nota mínima "7.0"
    E que o usuário logado é "ana@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" respondendo "Gosto de ensinar" à primeira pergunta
    Então a operação é recusada com a mensagem "Sua média na matéria (6.50) é menor que a nota mínima do processo (7.0)"

  Cenário: Média igual ou maior que a nota mínima (RN008)
    Dado que o processo "Seleção de Algoritmos" exige a nota mínima "7.86"
    E que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" respondendo "Gosto de ensinar" à primeira pergunta
    Então a inscrição de "lucas@aluno.edu" no processo "Seleção de Algoritmos" está "INSCRITA"

  Cenário: Monitor ativo da matéria não se inscreve (RN008)
    Dado que existe o processo "Seleção anterior de Algoritmos" da matéria "00008" com inscrições de "2027-01-02" a "2027-01-05"
    E que "lucas@aluno.edu" foi aprovado no processo "Seleção anterior de Algoritmos"
    E que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" respondendo "Gosto de ensinar" à primeira pergunta
    Então a operação é recusada com a mensagem "Você já é monitor da matéria deste processo"

  Cenário: Uma única inscrição em cada processo (RN008)
    Dado que "lucas@aluno.edu" já se inscreveu no processo "Seleção de Algoritmos"
    E que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" respondendo "Quero de novo" à primeira pergunta
    Então a operação é recusada com a mensagem "Você já está inscrito neste processo"

  Cenário: Uma inscrição ativa por vez (RN009)
    Dado que "lucas@aluno.edu" já se inscreveu no processo "Seleção de Algoritmos"
    E que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Cálculo" respondendo "Gosto de ensinar" à primeira pergunta
    Então a operação é recusada com a mensagem "Você já tem uma inscrição ativa no processo \"Seleção de Algoritmos\""

  Cenário: Inscrição reprovada não conta como ativa (RN009)
    Dado que existe o processo "Seleção anterior de Algoritmos" da matéria "00008" com inscrições de "2027-01-02" a "2027-01-05"
    E que "lucas@aluno.edu" foi reprovado no processo "Seleção anterior de Algoritmos"
    E que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Cálculo" respondendo "Gosto de ensinar" à primeira pergunta
    Então a inscrição de "lucas@aluno.edu" no processo "Seleção de Cálculo" está "INSCRITA"

  Cenário: Pergunta obrigatória sem resposta (RN010)
    Dado que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" sem responder à primeira pergunta
    Então a operação é recusada com a mensagem "Responda à pergunta obrigatória 1: Por que você quer ser monitor?"

  Cenário: Múltipla escolha aceita uma única opção do formulário (RN010)
    Dado que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" marcando "Manhã, Tarde" no turno
    Então a operação é recusada com a mensagem "Marque uma única opção na pergunta 2"

  Cenário: Arquivo PDF é guardado com a inscrição (RN011)
    Dado que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" enviando o arquivo "carta.pdf" de 1024 KB
    Então a inscrição de "lucas@aluno.edu" no processo "Seleção de Algoritmos" está "INSCRITA"
    E o arquivo "carta.pdf" fica guardado na pergunta 3 da inscrição de "lucas@aluno.edu" no processo "Seleção de Algoritmos"

  Esquema do Cenário: Só PDF de até 5 MB (RN011)
    Dado que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" enviando o arquivo "<arquivo>" de <tamanho> KB
    Então a operação é recusada com a mensagem "<mensagem>"

    Exemplos:
      | arquivo   | tamanho | mensagem                                         |
      | foto.png  | 100     | O arquivo da pergunta 3 precisa ser um PDF       |
      | carta.pdf | 6144    | O arquivo da pergunta 3 tem no máximo 5 MB       |

  Cenário: Formulário alterado durante o preenchimento (RN012)
    Dado que a professora salvou uma nova versão do formulário do processo "Seleção de Algoritmos"
    E que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" respondendo à versão 1 do formulário
    Então a operação é recusada com a mensagem "O formulário foi alterado enquanto você respondia: confira as perguntas da versão nova e envie de novo"

  Cenário: Aluno vê a página do processo aberto e do processo em que se inscreveu (RN007, RN013)
    Dado que existe o processo "Seleção anterior de Algoritmos" da matéria "00008" com inscrições de "2027-01-02" a "2027-01-05"
    E que existe o processo "Seleção encerrada de Cálculo" da matéria "00030" com inscrições de "2027-01-02" a "2027-01-05"
    E que "ana@aluno.edu" foi reprovado no processo "Seleção anterior de Algoritmos"
    E que o usuário logado é "ana@aluno.edu" com o papel "ALUNO"
    Então eu posso ver a página do processo "Seleção de Algoritmos"
    E eu posso ver a página do processo "Seleção anterior de Algoritmos"
    E eu não posso ver a página do processo "Seleção encerrada de Cálculo"

  Cenário: Aluno só vê a própria inscrição (RN013)
    Dado que "lucas@aluno.edu" já se inscreveu no processo "Seleção de Algoritmos"
    E que o usuário logado é "ana@aluno.edu" com o papel "ALUNO"
    Então eu não posso ver a inscrição de "lucas@aluno.edu" no processo "Seleção de Algoritmos"

  Cenário: Professora que gerencia o processo vê a inscrição (RN013)
    Dado que "lucas@aluno.edu" já se inscreveu no processo "Seleção de Algoritmos"
    E que o usuário logado é "helena@ajudanois.edu" com o papel "PROFESSOR"
    Então eu posso ver a inscrição de "lucas@aluno.edu" no processo "Seleção de Algoritmos"

  Cenário: Cancelar durante a avaliação e se inscrever em outro processo (RN014, RN009)
    Dado que existe o processo "Seleção anterior de Algoritmos" da matéria "00008" com inscrições de "2027-01-02" a "2027-02-05"
    E que "lucas@aluno.edu" já se inscreveu no processo "Seleção anterior de Algoritmos"
    E que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu cancelo a minha inscrição no processo "Seleção anterior de Algoritmos"
    E eu me inscrevo no processo "Seleção de Cálculo" respondendo "Gosto de ensinar" à primeira pergunta
    Então a inscrição de "lucas@aluno.edu" no processo "Seleção anterior de Algoritmos" está "CANCELADA"
    E a inscrição de "lucas@aluno.edu" no processo "Seleção de Cálculo" está "INSCRITA"

  Cenário: Depois de cancelar, inscreve-se de novo no mesmo processo (RN014)
    Dado que "lucas@aluno.edu" já se inscreveu no processo "Seleção de Algoritmos"
    E que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu cancelo a minha inscrição no processo "Seleção de Algoritmos"
    E eu me inscrevo no processo "Seleção de Algoritmos" respondendo "Mudei de ideia" à primeira pergunta
    Então a inscrição de "lucas@aluno.edu" no processo "Seleção de Algoritmos" está "INSCRITA"
    E a inscrição de "lucas@aluno.edu" no processo "Seleção de Algoritmos" tem a resposta "Mudei de ideia" na pergunta 1
    E o processo "Seleção de Algoritmos" tem uma única inscrição de "lucas@aluno.edu"

  Cenário: A inscrição guarda as horas que a monitoria vale no momento dela (F08, RN004)
    Dado que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu me inscrevo no processo "Seleção de Algoritmos" respondendo "Gosto de ensinar" à primeira pergunta
    E a coordenação passa a dar 20 horas por monitoria
    Então a inscrição de "lucas@aluno.edu" no processo "Seleção de Algoritmos" guarda 10 horas por monitoria
    Quando eu cancelo a minha inscrição no processo "Seleção de Algoritmos"
    E eu me inscrevo no processo "Seleção de Algoritmos" respondendo "Mudei de ideia" à primeira pergunta
    Então a inscrição de "lucas@aluno.edu" no processo "Seleção de Algoritmos" guarda 20 horas por monitoria

  Cenário: Depois do resultado, não cancela (RN014)
    Dado que existe o processo "Seleção anterior de Algoritmos" da matéria "00008" com inscrições de "2027-01-02" a "2027-02-05"
    E que "lucas@aluno.edu" foi aprovado no processo "Seleção anterior de Algoritmos"
    E que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu cancelo a minha inscrição no processo "Seleção anterior de Algoritmos"
    Então a operação é recusada com a mensagem "O candidato já foi avaliado"

  Cenário: Processo cancelado não aceita cancelar a inscrição (RN014)
    Dado que "lucas@aluno.edu" já se inscreveu no processo "Seleção de Algoritmos"
    E que o processo "Seleção de Algoritmos" foi cancelado pela professora
    E que o usuário logado é "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu cancelo a minha inscrição no processo "Seleção de Algoritmos"
    Então a operação é recusada com a mensagem "O processo já foi finalizado ou cancelado: a inscrição não pode mais ser cancelada"

  Cenário: Aluno não cancela a inscrição de outro aluno (RN014)
    Dado que "lucas@aluno.edu" já se inscreveu no processo "Seleção de Algoritmos"
    E que o usuário logado é "ana@aluno.edu" com o papel "ALUNO"
    Quando eu cancelo a inscrição de "lucas@aluno.edu" no processo "Seleção de Algoritmos"
    Então a operação é recusada por falta de autorização

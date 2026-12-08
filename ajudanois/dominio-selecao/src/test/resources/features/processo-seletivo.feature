# language: pt
Funcionalidade: Gerenciar processo seletivo (F02)
  Para escolher os monitores de uma matéria
  Como professor ou coordenador
  Quero criar o processo seletivo, montar o formulário, avaliar os candidatos e alocar os aprovados nas salas

  Contexto:
    Dado que a matéria "00008" é lecionada por "helena@ajudanois.edu, ricardo@ajudanois.edu"
    E que a matéria "00030" é lecionada por "ricardo@ajudanois.edu"
    E que a sala "Turma A" da matéria "00008" tem o professor "helena@ajudanois.edu" e no máximo 2 monitores
    E que a sala "Turma B" da matéria "00008" tem o professor "ricardo@ajudanois.edu" e no máximo 1 monitores
    E que a sala "Cálculo A" da matéria "00030" tem o professor "ricardo@ajudanois.edu" e no máximo 1 monitores
    E que a data de hoje é "2027-01-10"

  Cenário: Professor cria um processo da matéria que leciona (RN001, RN003, RN007)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu crio o processo "Seleção 2027.1" da matéria "00008" com 2 vagas, inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A"
    Então o processo "Seleção 2027.1" fica na situação "INSCRICOES_ABERTAS"
    E o processo "Seleção 2027.1" tem o responsável "helena@ajudanois.edu" e o formulário ainda não montado

  Cenário: Aluno não cria processo (RN001)
    Dado que entrei como "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu crio o processo "Seleção 2027.1" da matéria "00008" com 2 vagas, inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A"
    Então o pedido é recusado por falta de autorização

  Cenário: Professor só cria processos das matérias que leciona (RN001)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu crio o processo "Seleção de Cálculo" da matéria "00030" com 1 vagas, inscrições de "2027-02-01" a "2027-02-20" e as salas "Cálculo A"
    Então o pedido é recusado com a mensagem "Você só gerencia processos seletivos das matérias que leciona"

  Cenário: Matéria arquivada não aceita processo novo (RN001)
    Dado que entrei como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    E que a matéria "00030" foi arquivada
    Quando eu crio o processo "Seleção de Cálculo" da matéria "00030" com 1 vagas, inscrições de "2027-02-01" a "2027-02-20" e as salas "Cálculo A"
    Então o pedido é recusado com a mensagem "A matéria está arquivada: escolha uma matéria ativa"

  Esquema do Cenário: Datas e vagas inválidas (RN002)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu crio o processo "Seleção 2027.1" da matéria "00008" com <vagas> vagas, inscrições de "<inicio>" a "<fim>" e as salas "Turma A"
    Então o pedido é recusado com a mensagem "<mensagem>"

    Exemplos:
      | vagas | inicio     | fim        | mensagem                                                          |
      | 0     | 2027-02-01 | 2027-02-20 | A quantidade de vagas deve ser um número inteiro maior que zero |
      | 2     | 2027-02-20 | 2027-02-01 | O fim das inscrições não pode ser anterior ao início             |
      | 2     | 2027-01-09 | 2027-02-20 | As inscrições não podem começar antes de hoje                    |

  Esquema do Cenário: As vagas não passam dos lugares livres nas salas escolhidas (RN002)
    Dado que entrei como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu crio o processo "Seleção 2027.1" da matéria "00008" com <vagas> vagas, inscrições de "2027-02-01" a "2027-02-20" e as salas "<salas>"
    Então o pedido é recusado com a mensagem "As vagas não podem passar de <limite>, que é quantos monitores do processo cabem nas salas escolhidas"

    Exemplos:
      | vagas | salas            | limite |
      | 3     | Turma A          | 2      |
      | 4     | Turma A, Turma B | 3      |

  Cenário: As vagas podem ocupar todos os lugares livres das salas (RN002)
    Dado que entrei como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu crio o processo "Seleção 2027.1" da matéria "00008" com 3 vagas, inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A, Turma B"
    Então o processo "Seleção 2027.1" fica na situação "INSCRICOES_ABERTAS"

  Cenário: O monitor de outro processo já ocupa um lugar da sala (RN002)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-05" e as salas "Turma A"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que eu aprovei "lucas@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A"
    Quando eu crio o processo "Seleção 2027.1" da matéria "00008" com 2 vagas, inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A"
    Então o pedido é recusado com a mensagem "As vagas não podem passar de 1, que é quantos monitores do processo cabem nas salas escolhidas"

  Cenário: Ao alterar, as vagas preenchidas contam no limite das vagas (RN002, RN004)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-05" e as salas "Turma A"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que eu aprovei "lucas@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A"
    Quando eu mudo as vagas do processo "Seleção 2026.2" para 2
    Então o processo "Seleção 2026.2" fica na situação "EM_AVALIACAO"
    Quando eu mudo as vagas do processo "Seleção 2026.2" para 3
    Então o pedido é recusado com a mensagem "As vagas não podem passar de 2, que é quantos monitores do processo cabem nas salas escolhidas"

  Cenário: As inscrições podem começar hoje (RN002)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu crio o processo "Seleção 2027.1" da matéria "00008" com 2 vagas, inscrições de "2027-01-10" a "2027-02-20" e as salas "Turma A"
    Então o processo "Seleção 2027.1" fica na situação "INSCRICOES_ABERTAS"

  Cenário: Ao alterar, uma nova data de início também não fica no passado (RN002, RN004)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-20" e as salas "Turma A"
    Quando eu mudo as inscrições do processo "Seleção 2026.2" para "2027-01-05" a "2027-01-20"
    Então o pedido é recusado com a mensagem "As inscrições não podem começar antes de hoje"

  Cenário: Ao alterar, a data de início que já passou pode continuar (RN002, RN004)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-20" e as salas "Turma A"
    Quando eu mudo as inscrições do processo "Seleção 2026.2" para "2026-12-01" a "2027-01-31"
    Então o processo "Seleção 2026.2" fica na situação "INSCRICOES_ABERTAS"

  Esquema do Cenário: Inscrições abertas desde a criação até o fim do prazo (RN003)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que eu criei o processo "Seleção 2027.1" com inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A"
    Quando a data de hoje passa a ser "<hoje>"
    Então o processo "Seleção 2027.1" fica na situação "<situacao>"

    Exemplos:
      | hoje       | situacao           |
      | 2027-01-10 | INSCRICOES_ABERTAS |
      | 2027-01-31 | INSCRICOES_ABERTAS |
      | 2027-02-01 | INSCRICOES_ABERTAS |
      | 2027-02-20 | INSCRICOES_ABERTAS |
      | 2027-02-21 | EM_AVALIACAO       |

  Cenário: Professor finaliza as inscrições antes do prazo e avalia os candidatos (RN003, RN010)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-20" e as salas "Turma A"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    Quando eu finalizo as inscrições do processo "Seleção 2026.2"
    Então o processo "Seleção 2026.2" fica na situação "EM_AVALIACAO"
    Quando eu aprovo "lucas@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A"
    Então "lucas@aluno.edu" passa a ser monitor da matéria "00008" no semestre "2026.2"
    E "lucas@aluno.edu" é monitor das salas "Turma A"

  Cenário: Inscrições finalizadas não abrem de novo (RN003)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que eu criei o processo "Seleção 2027.1" com inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A"
    Quando a data de hoje passa a ser "2027-02-01"
    E que eu finalizei as inscrições do processo "Seleção 2027.1"
    Quando eu finalizo as inscrições do processo "Seleção 2027.1"
    Então o pedido é recusado com a mensagem "As inscrições do processo já foram finalizadas"
    Quando a data de hoje passa a ser "2027-02-05"
    Então o processo "Seleção 2027.1" fica na situação "EM_AVALIACAO"

  Cenário: Inscrições não são finalizadas antes da data de início (RN003)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que eu criei o processo "Seleção 2027.1" com inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A"
    Quando eu finalizo as inscrições do processo "Seleção 2027.1"
    Então o pedido é recusado com a mensagem "As inscrições só podem ser finalizadas a partir da data de início"

  Cenário: Inscrições que terminaram pelo prazo não são finalizadas de novo (RN003)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-05" e as salas "Turma A"
    Quando eu finalizo as inscrições do processo "Seleção 2026.2"
    Então o pedido é recusado com a mensagem "As inscrições do processo já foram finalizadas"

  Cenário: Coordenador finaliza as inscrições de qualquer processo (RN001, RN003)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que eu criei o processo "Seleção 2027.1" com inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A"
    Quando a data de hoje passa a ser "2027-02-01"
    E que entrei como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu finalizo as inscrições do processo "Seleção 2027.1"
    Então o processo "Seleção 2027.1" fica na situação "EM_AVALIACAO"

  Cenário: Professor de outra matéria não finaliza as inscrições (RN001, RN003)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que eu criei o processo "Seleção 2027.1" com inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A"
    E que a matéria "00008" passou a ser lecionada só por "ricardo@ajudanois.edu"
    Quando eu finalizo as inscrições do processo "Seleção 2027.1"
    Então o pedido é recusado por falta de autorização

  Cenário: Professor só escolhe salas da matéria de que participa (RN006)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu crio o processo "Seleção 2027.1" da matéria "00008" com 2 vagas, inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A, Turma B"
    Então o pedido é recusado com a mensagem "Você só escolhe salas de que participa como professor: Turma B"

  Cenário: Sala de outra matéria não entra no processo (RN006)
    Dado que entrei como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu crio o processo "Seleção 2027.1" da matéria "00008" com 2 vagas, inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A, Cálculo A"
    Então o pedido é recusado com a mensagem "A sala Cálculo A não é da matéria do processo"

  Cenário: Coordenador escolhe qualquer sala ativa da matéria (RN001, RN006)
    Dado que entrei como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu crio o processo "Seleção 2027.1" da matéria "00008" com 2 vagas, inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A, Turma B"
    Então o processo "Seleção 2027.1" fica na situação "INSCRICOES_ABERTAS"

  Cenário: Professor de outra matéria não gerencia o processo (RN001)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que eu criei o processo "Seleção 2027.1" com inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A"
    E que a matéria "00008" passou a ser lecionada só por "ricardo@ajudanois.edu"
    Quando eu cancelo o processo "Seleção 2027.1"
    Então o pedido é recusado por falta de autorização

  Cenário: Montar o formulário gera uma versão nova a cada vez (RN007, RN009)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que eu criei o processo "Seleção 2027.1" com inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A"
    Quando eu salvo o formulário do processo "Seleção 2027.1" com as perguntas:
      | enunciado                 | tipo             | obrigatoria | opcoes       |
      | Por que quer ser monitor? | TEXTO_LONGO      | sim         |              |
      | Turno disponível          | MULTIPLA_ESCOLHA | não         | Manhã, Tarde |
    E eu salvo o formulário do processo "Seleção 2027.1" com as perguntas:
      | enunciado                 | tipo        | obrigatoria | opcoes |
      | Por que quer ser monitor? | TEXTO_LONGO | sim         |        |
    Então o formulário do processo "Seleção 2027.1" está na versão 2 com as perguntas "Por que quer ser monitor?"

  Cenário: O formulário é percorrido em ordem pelo iterador (RN007)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que eu criei o processo "Seleção 2027.1" com inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A"
    Quando eu salvo o formulário do processo "Seleção 2027.1" com as perguntas:
      | enunciado           | tipo           | obrigatoria | opcoes |
      | Apresente-se        | TEXTO_CURTO    | sim         |        |
      | Envie o seu horário | ENVIO_ARQUIVO  | não         |        |
      | Por que monitoria?  | TEXTO_LONGO    | sim         |        |
    Então percorrer o formulário do processo "Seleção 2027.1" dá "1. Apresente-se, 2. Envie o seu horário, 3. Por que monitoria?"
    E as perguntas obrigatórias do processo "Seleção 2027.1" são as de número "1, 3"

  Esquema do Cenário: Perguntas de marcar têm pelo menos duas opções (RN008)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que eu criei o processo "Seleção 2027.1" com inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A"
    Quando eu salvo o formulário do processo "Seleção 2027.1" com as perguntas:
      | enunciado | tipo   | obrigatoria | opcoes   |
      | Turno     | <tipo> | sim         | <opcoes> |
    Então o pedido é recusado com a mensagem "<mensagem>"

    Exemplos:
      | tipo             | opcoes       | mensagem                                                                        |
      | MULTIPLA_ESCOLHA | Manhã        | Perguntas de múltipla escolha e de caixas de seleção têm pelo menos duas opções |
      | CAIXAS_SELECAO   | Manhã, manhã | A pergunta tem opções repetidas                                                 |
      | TEXTO_CURTO      | Manhã, Tarde | Só perguntas de múltipla escolha e de caixas de seleção têm opções              |

  Cenário: Formulário bloqueado enquanto houver inscritos (RN009)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-20" e as salas "Turma A"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    Quando eu salvo o formulário do processo "Seleção 2026.2" com as perguntas:
      | enunciado    | tipo        | obrigatoria | opcoes |
      | Apresente-se | TEXTO_CURTO | sim         |        |
    Então o pedido é recusado com a mensagem "O formulário não pode ser editado enquanto houver alunos inscritos"

  Cenário: Inscrição cancelada não bloqueia o formulário (RN009)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-20" e as salas "Turma A"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que "lucas@aluno.edu" cancelou a inscrição no processo "Seleção 2026.2"
    Quando eu salvo o formulário do processo "Seleção 2026.2" com as perguntas:
      | enunciado    | tipo        | obrigatoria | opcoes |
      | Apresente-se | TEXTO_CURTO | sim         |        |
    Então o formulário do processo "Seleção 2026.2" está na versão 2 com as perguntas "Apresente-se"

  Cenário: Com inscritos, a matéria não muda (RN004)
    Dado que entrei como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-20" e as salas "Turma A"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    Quando eu troco a matéria do processo "Seleção 2026.2" para "00030" com as salas "Cálculo A"
    Então o pedido é recusado com a mensagem "A matéria não pode mais mudar porque o processo já tem inscritos"

  Cenário: Sem inscritos, todos os campos podem mudar (RN004)
    Dado que entrei como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    E que o processo "Seleção 2026.2" com 1 vagas tem inscrições de "2026-12-01" a "2027-01-20" e as salas "Turma A"
    Quando eu troco a matéria do processo "Seleção 2026.2" para "00030" com as salas "Cálculo A"
    Então o processo "Seleção 2026.2" é da matéria "00030"

  Cenário: As vagas não ficam abaixo das já preenchidas (RN004)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-05" e as salas "Turma A"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que "ana@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que eu aprovei "lucas@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A"
    E que eu aprovei "ana@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A"
    Quando eu mudo as vagas do processo "Seleção 2026.2" para 1
    Então o pedido é recusado com a mensagem "As vagas não podem ficar abaixo das 2 já preenchidas"

  Cenário: Processo sem inscrições é excluído (RN005)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que eu criei o processo "Seleção 2027.1" com inscrições de "2027-02-01" a "2027-02-20" e as salas "Turma A"
    Quando eu excluo o processo "Seleção 2027.1"
    Então o processo "Seleção 2027.1" não existe mais

  Cenário: Processo com inscrições só pode ser cancelado, e os candidatos são avisados (RN005)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-20" e as salas "Turma A"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que "ana@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que "ana@aluno.edu" cancelou a inscrição no processo "Seleção 2026.2"
    Quando eu excluo o processo "Seleção 2026.2"
    Então o pedido é recusado com a mensagem "O processo já recebeu inscrições: ele só pode ser cancelado"
    Quando eu cancelo o processo "Seleção 2026.2"
    Então o processo "Seleção 2026.2" fica na situação "CANCELADO"
    E é enviado o aviso "Processo seletivo cancelado: Seleção 2026.2" para "lucas@aluno.edu"

  Cenário: Processo finalizado não é cancelado nem excluído (RN005)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-05" e as salas "Turma A"
    E que eu finalizei o processo "Seleção 2026.2"
    Quando eu cancelo o processo "Seleção 2026.2"
    Então o pedido é recusado com a mensagem "O processo finalizado não pode ser cancelado"
    Quando eu excluo o processo "Seleção 2026.2"
    Então o pedido é recusado com a mensagem "O processo finalizado não pode ser excluído"

  Cenário: Candidatos só são avaliados com o processo em avaliação (RN010)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-20" e as salas "Turma A"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    Quando eu aprovo "lucas@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A"
    Então o pedido é recusado com a mensagem "O processo precisa estar em avaliação"

  Cenário: Aprovado vira monitor e é alocado nas salas escolhidas (RN010, RN011, RN012)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-05" e as salas "Turma A, Turma B"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    Quando eu aprovo "lucas@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A, Turma B"
    Então a inscrição de "lucas@aluno.edu" no processo "Seleção 2026.2" fica "APROVADA"
    E "lucas@aluno.edu" é monitor das salas "Turma A, Turma B"
    E "lucas@aluno.edu" passa a ser monitor da matéria "00008" no semestre "2026.2"

  Cenário: O aprovado fica em pelo menos uma sala do processo (RN012)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-05" e as salas "Turma A"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    Quando eu aprovo "lucas@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma B"
    Então o pedido é recusado com a mensagem "A sala 2 não é uma sala deste processo"
    Quando eu aprovo "lucas@aluno.edu" no processo "Seleção 2026.2" para as salas ""
    Então o pedido é recusado com a mensagem "Escolha pelo menos uma sala do Classroom"

  Cenário: Os aprovados não passam das vagas (RN010)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" com 1 vagas tem inscrições de "2026-12-01" a "2027-01-05" e as salas "Turma A"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que "ana@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que eu aprovei "lucas@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A"
    Quando eu aprovo "ana@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A"
    Então o pedido é recusado com a mensagem "Todas as vagas do processo já foram preenchidas"

  Cenário: O aprovado em duas salas ocupa duas vagas (RN010)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" com 2 vagas tem inscrições de "2026-12-01" a "2027-01-05" e as salas "Turma A, Turma B"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que "ana@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que eu aprovei "lucas@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A, Turma B"
    Quando eu mudo as vagas do processo "Seleção 2026.2" para 1
    Então o pedido é recusado com a mensagem "As vagas não podem ficar abaixo das 2 já preenchidas"
    Quando eu aprovo "ana@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A"
    Então o pedido é recusado com a mensagem "Todas as vagas do processo já foram preenchidas"
    Quando eu mudo as vagas do processo "Seleção 2026.2" para 3
    E eu aprovo "ana@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A"
    Então a inscrição de "ana@aluno.edu" no processo "Seleção 2026.2" fica "APROVADA"

  Cenário: Não dá para aprovar em mais salas do que as vagas que restam (RN010)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" com 1 vagas tem inscrições de "2026-12-01" a "2027-01-05" e as salas "Turma A, Turma B"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    Quando eu aprovo "lucas@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A, Turma B"
    Então o pedido é recusado com a mensagem "Cada sala ocupa uma vaga, e o processo só tem mais 1"
    E a inscrição de "lucas@aluno.edu" no processo "Seleção 2026.2" fica "INSCRITA"

  Cenário: Sala cheia não recebe monitor (RN013)
    Dado que entrei como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-05" e as salas "Turma B"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que "ana@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que eu aprovei "lucas@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma B"
    Quando eu aprovo "ana@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma B"
    Então o pedido é recusado com a mensagem "A sala já tem o máximo de monitores"
    E a inscrição de "ana@aluno.edu" no processo "Seleção 2026.2" fica "INSCRITA"

  Cenário: Reprovado vai para a lista de espera e não é avaliado de novo (RN010, RN014)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-05" e as salas "Turma A"
    E que "ana@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    Quando eu reprovo "ana@aluno.edu" no processo "Seleção 2026.2"
    Então a inscrição de "ana@aluno.edu" no processo "Seleção 2026.2" fica "REPROVADA"
    Quando eu aprovo "ana@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A"
    Então o pedido é recusado com a mensagem "O candidato já foi avaliado"

  Cenário: Só finaliza com todos os candidatos avaliados (RN015)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-05" e as salas "Turma A"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    Quando eu finalizo o processo "Seleção 2026.2"
    Então o pedido é recusado com a mensagem "Ainda há candidatos aguardando avaliação"

  Cenário: Ao finalizar, cada candidato recebe o resultado (RN014, RN015)
    Dado que entrei como "helena@ajudanois.edu" com o papel "PROFESSOR"
    E que o processo "Seleção 2026.2" tem inscrições de "2026-12-01" a "2027-01-05" e as salas "Turma A"
    E que "lucas@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que "ana@aluno.edu" se inscreveu no processo "Seleção 2026.2"
    E que eu aprovei "lucas@aluno.edu" no processo "Seleção 2026.2" para as salas "Turma A"
    E que eu reprovei "ana@aluno.edu" no processo "Seleção 2026.2"
    Quando eu finalizo o processo "Seleção 2026.2"
    Então o processo "Seleção 2026.2" fica na situação "FINALIZADO"
    E é enviado o aviso "Resultado do processo seletivo: Seleção 2026.2" de aprovação para "lucas@aluno.edu"
    E é enviado o aviso "Resultado do processo seletivo: Seleção 2026.2" de lista de espera para "ana@aluno.edu"

# language: pt
Funcionalidade: Publicar postagens no mural da sala
  Para manter a turma informada e organizada
  Como coordenador, professor ou monitor da sala
  Quero publicar, editar, fixar e excluir postagens de cada tipo no mural,
  e os alunos querem ver o mural e marcar os comunicados como lidos

  Contexto:
    Dado que a sala "Algoritmos" está ativa, com o professor "helena@ajudanois.edu", o monitor "carlos@aluno.edu" e os alunos "lucas@aluno.edu, ana@aluno.edu, bruno@aluno.edu"
    E que os tipos de postagem do sistema e o tipo personalizado "Evento" estão ativos

  # RN001
  Cenário: O professor da sala publica uma postagem extra
    Quando "helena@ajudanois.edu" publica no mural uma postagem do tipo "Extra":
      | título | Boas-vindas            |
      | texto  | Sejam bem-vindos à monitoria |
    Então a postagem "Boas-vindas" está no mural, do tipo "Extra", com o autor "helena@ajudanois.edu"

  Cenário: O monitor da sala publica uma postagem
    Quando "carlos@aluno.edu" publica no mural uma postagem do tipo "Extra":
      | título | Plantão de dúvidas |
      | texto  | Quinta às 18h      |
    Então a postagem "Plantão de dúvidas" está no mural, do tipo "Extra", com o autor "carlos@aluno.edu"

  Cenário: O coordenador publica em qualquer sala
    Quando "coordenacao@ajudanois.edu" publica no mural uma postagem do tipo "Extra":
      | título | Aviso da coordenação |
      | texto  | Semana de provas     |
    Então a postagem "Aviso da coordenação" está no mural, do tipo "Extra", com o autor "coordenacao@ajudanois.edu"

  Esquema do Cenário: Alunos e professores de fora da sala não publicam
    Quando "<pessoa>" publica no mural uma postagem do tipo "Extra":
      | título | Tentativa |
      | texto  | Texto     |
    Então a publicação no mural é recusada com a mensagem "<mensagem>"

    Exemplos:
      | pessoa                | mensagem                                                                   |
      | lucas@aluno.edu       | Somente coordenadores, professores e monitores da sala publicam no mural |
      | ricardo@ajudanois.edu | Somente coordenadores, professores e monitores da sala publicam no mural |

  Cenário: Não se publica numa sala arquivada
    Dado que a sala "Algoritmos" foi arquivada
    Quando "helena@ajudanois.edu" publica no mural uma postagem do tipo "Extra":
      | título | Tentativa |
      | texto  | Texto     |
    Então a publicação no mural é recusada com a mensagem "A sala está arquivada e é somente para leitura"

  # RN002
  Cenário: Um tipo personalizado ativo funciona como o Extra
    Quando "helena@ajudanois.edu" publica no mural uma postagem do tipo "Evento":
      | título | Semana da computação         |
      | texto  | Palestras no auditório       |
      | link   | https://semana.exemplo.edu   |
    Então a postagem "Semana da computação" está no mural, do tipo "Evento", com o autor "helena@ajudanois.edu"

  Cenário: Um tipo desativado não pode ser escolhido
    Dado que a coordenação desativou o tipo "Evento"
    Quando "helena@ajudanois.edu" publica no mural uma postagem do tipo "Evento":
      | título | Semana da computação   |
      | texto  | Palestras no auditório |
    Então a publicação no mural é recusada com a mensagem "O tipo de postagem Evento está desativado: escolha um tipo ativo"

  Esquema do Cenário: Atividade, chamada e avaliação não são publicadas pelo mural
    Quando "helena@ajudanois.edu" publica no mural uma postagem do tipo "<tipo>":
      | título | Tentativa |
    Então a publicação no mural é recusada com a mensagem "<mensagem>"

    Exemplos:
      | tipo      | mensagem                                                   |
      | Atividade | A atividade é publicada pela página de atividades da sala |
      | Chamada   | A chamada é publicada pela página de presença da sala     |
      | Avaliação | A avaliação é publicada pela página de avaliações da sala |

  # RN003
  Cenário: O sistema informa os campos que faltam
    Quando "helena@ajudanois.edu" publica no mural uma postagem do tipo "Aula":
      | título | Revisão de ponteiros |
    Então a publicação no mural é recusada com a mensagem "Preencha os campos obrigatórios: data, horário de início, link da aula"

  Cenário: O título tem no máximo 120 caracteres
    Quando "helena@ajudanois.edu" publica no mural uma postagem do tipo "Extra" com um título de 121 caracteres
    Então a publicação no mural é recusada com a mensagem "O título tem no máximo 120 caracteres"

  Cenário: Campos de outro tipo não são aceitos
    Quando "helena@ajudanois.edu" publica no mural uma postagem do tipo "Extra":
      | título  | Boas-vindas |
      | texto   | Olá         |
      | unidade | Recursão    |
    Então a publicação no mural é recusada com a mensagem "Este tipo de postagem não tem os campos: unidade ou assunto"

  # RN004
  Cenário: Publicar uma aula
    Quando "helena@ajudanois.edu" publica no mural uma postagem do tipo "Aula":
      | título  | Revisão de ponteiros            |
      | data    | 2026-12-10                      |
      | horário | 19:00                           |
      | link    | https://meet.google.com/abc-def |
    Então a postagem "Revisão de ponteiros" está no mural, do tipo "Aula", com o autor "helena@ajudanois.edu"
    E a aula "Revisão de ponteiros" acontece em "2026-12-10" às "19:00" pelo link "https://meet.google.com/abc-def"

  # RN005
  Cenário: O comunicado para a sala toda avisa todos os alunos por e-mail
    Quando "helena@ajudanois.edu" publica no mural uma postagem do tipo "Comunicado":
      | título        | Prova adiada                 |
      | texto         | A prova passou para dia 15.  |
      | destinatários | sala toda                    |
      | urgente       | sim                          |
    Então a postagem "Prova adiada" está no mural, do tipo "Comunicado", com o autor "helena@ajudanois.edu"
    E um e-mail com o assunto "[Urgente] Novo comunicado em Algoritmos: Prova adiada" é enviado para "lucas@aluno.edu, ana@aluno.edu, bruno@aluno.edu"

  Cenário: O comunicado para alunos específicos só é visto por eles e pela equipe
    Dado que "helena@ajudanois.edu" publicou o comunicado "Recado" para "ana@aluno.edu"
    Então um e-mail com o assunto "Novo comunicado em Algoritmos: Recado" é enviado para "ana@aluno.edu"
    E a postagem "Recado" é visível para "ana@aluno.edu, carlos@aluno.edu, helena@ajudanois.edu, coordenacao@ajudanois.edu"
    E a postagem "Recado" não é visível para "lucas@aluno.edu, bruno@aluno.edu"

  Cenário: Os destinatários precisam ser alunos da sala
    Quando "helena@ajudanois.edu" publica no mural uma postagem do tipo "Comunicado":
      | título        | Recado            |
      | texto         | Olá               |
      | destinatários | maria@aluno.edu   |
    Então a publicação no mural é recusada com a mensagem "maria@aluno.edu não é aluno da sala"

  # RN006
  Cenário: O aluno destinatário marca o comunicado como lido
    Dado que "helena@ajudanois.edu" publicou o comunicado "Prova adiada" para "sala toda"
    Quando "ana@aluno.edu" marca o comunicado "Prova adiada" como lido
    Então o comunicado "Prova adiada" tem 1 leitura

  Cenário: O comunicado não é lido duas vezes pelo mesmo aluno
    Dado que "helena@ajudanois.edu" publicou o comunicado "Prova adiada" para "sala toda"
    E que "ana@aluno.edu" marcou o comunicado "Prova adiada" como lido
    Quando "ana@aluno.edu" marca o comunicado "Prova adiada" como lido
    Então a ação no mural é recusada por falta de permissão
    E o comunicado "Prova adiada" tem 1 leitura

  # RN007
  Cenário: Publicar material didático com arquivo
    Quando "carlos@aluno.edu" publica no mural uma postagem do tipo "Material didático":
      | título  | Lista 3    |
      | unidade | Recursão   |
      | anexo   | lista3.pdf |
    Então a postagem "Lista 3" está no mural, do tipo "Material didático", com o autor "carlos@aluno.edu"

  Cenário: O material didático precisa de arquivo ou link
    Quando "carlos@aluno.edu" publica no mural uma postagem do tipo "Material didático":
      | título  | Lista 3  |
      | unidade | Recursão |
    Então a publicação no mural é recusada com a mensagem "Informe um arquivo ou um link para o material didático"

  # RN008
  Cenário: O anexo tem no máximo 10 MB
    Quando "helena@ajudanois.edu" publica no mural uma postagem do tipo "Extra" com um anexo de 11 MB
    Então a publicação no mural é recusada com a mensagem "O arquivo tem no máximo 10 MB"

  # RN009
  Cenário: Links precisam começar com http ou https
    Quando "helena@ajudanois.edu" publica no mural uma postagem do tipo "Extra":
      | título | Boas-vindas      |
      | texto  | Olá              |
      | link   | ftp://exemplo.edu |
    Então a publicação no mural é recusada com a mensagem "Informe um link válido, começando com http:// ou https://"

  # RN010
  Cenário: Fixar e desafixar um comunicado
    Dado que "helena@ajudanois.edu" publicou o comunicado "Prova adiada" para "sala toda"
    Quando "helena@ajudanois.edu" fixa a postagem "Prova adiada"
    Então a postagem "Prova adiada" está fixada
    Quando "helena@ajudanois.edu" desafixa a postagem "Prova adiada"
    Então a postagem "Prova adiada" não está fixada

  Cenário: Somente comunicados são fixados
    Dado que "helena@ajudanois.edu" publicou a postagem extra "Boas-vindas"
    Quando "helena@ajudanois.edu" fixa a postagem "Boas-vindas"
    Então a ação no mural é recusada por falta de permissão

  # RN011
  Cenário: O autor edita a postagem e as leituras do comunicado voltam a zero
    Dado que "helena@ajudanois.edu" publicou o comunicado "Prova adiada" para "sala toda"
    E que "ana@aluno.edu" marcou o comunicado "Prova adiada" como lido
    Quando "helena@ajudanois.edu" muda o título da postagem "Prova adiada" para "Prova adiada para dia 15"
    Então a postagem "Prova adiada para dia 15" está editada
    E o comunicado "Prova adiada para dia 15" tem 0 leituras

  Cenário: Somente o autor edita
    Dado que "carlos@aluno.edu" publicou a postagem extra "Plantão"
    Quando "helena@ajudanois.edu" muda o título da postagem "Plantão" para "Plantão de dúvidas"
    Então a ação no mural é recusada por falta de permissão

  Cenário: O tipo da postagem não muda na edição
    Dado que "helena@ajudanois.edu" publicou a postagem extra "Boas-vindas"
    Quando "helena@ajudanois.edu" muda o tipo da postagem "Boas-vindas" para "Evento"
    Então a publicação no mural é recusada com a mensagem "O tipo, a sala e o autor da postagem não mudam na edição"

  # RN012
  Esquema do Cenário: Quem exclui uma postagem do monitor
    Dado que "carlos@aluno.edu" publicou a postagem extra "Plantão"
    Quando "<pessoa>" exclui a postagem "Plantão"
    Então a postagem "Plantão" <resultado>

    Exemplos:
      | pessoa                    | resultado                 |
      | carlos@aluno.edu          | não está mais no mural    |
      | helena@ajudanois.edu      | não está mais no mural    |
      | coordenacao@ajudanois.edu | não está mais no mural    |
      | lucas@aluno.edu           | continua no mural         |

  Cenário: O monitor não exclui a postagem do professor
    Dado que "helena@ajudanois.edu" publicou a postagem extra "Boas-vindas"
    Quando "carlos@aluno.edu" exclui a postagem "Boas-vindas"
    Então a postagem "Boas-vindas" continua no mural

  # RN013
  Esquema do Cenário: Quem vê o mural da sala
    Quando "<pessoa>" abre o mural da sala
    Então o mural <resultado>

    Exemplos:
      | pessoa                    | resultado                                  |
      | lucas@aluno.edu           | é mostrado, sem os comunicados de outros   |
      | carlos@aluno.edu          | é mostrado, com todos os comunicados       |
      | coordenacao@ajudanois.edu | é mostrado, com todos os comunicados       |
      | maria@aluno.edu           | é recusado por falta de permissão          |

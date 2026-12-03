# language: pt
Funcionalidade: Avaliação avulsa do monitor
  Para dizer o que acho do monitor da sala, sem me identificar
  Como aluno da sala
  Quero enviar, editar, excluir e ocultar avaliações avulsas, só com texto, no máximo uma por mês

  Contexto:
    Dado a sala da avaliação avulsa, com a professora "helena@ajudanois.edu", o monitor "bruno@aluno.edu" e os alunos "lucas@aluno.edu" e "ana@aluno.edu"

  # RN001 e RN002
  Cenário: O aluno da sala avalia o monitor só com texto
    Dado que "lucas@aluno.edu" usa a avaliação avulsa
    Quando é enviada a avaliação avulsa do monitor "bruno@aluno.edu" com o texto "Explica bem, mas às vezes começa atrasado."
    Então a ação na avaliação avulsa é concluída
    E a sala tem 1 avaliação avulsa na situação "ENVIADA"

  Cenário: Professores não enviam avaliação avulsa
    Dado que "helena@ajudanois.edu" usa a avaliação avulsa
    Quando é enviada a avaliação avulsa do monitor "bruno@aluno.edu" com o texto "Muito bom."
    Então a ação na avaliação avulsa é negada por falta de autorização

  Cenário: O monitor não avalia
    Dado que "bruno@aluno.edu" usa a avaliação avulsa
    Quando é enviada a avaliação avulsa do monitor "bruno@aluno.edu" com o texto "Sou ótimo."
    Então a ação na avaliação avulsa é recusada com a mensagem "Só os alunos ativos da sala avaliam o monitor"

  Cenário: Só se avalia um monitor da sala
    Dado que "lucas@aluno.edu" usa a avaliação avulsa
    Quando é enviada a avaliação avulsa do monitor "ana@aluno.edu" com o texto "Ajuda bastante."
    Então a ação na avaliação avulsa é recusada com a mensagem "Escolha um monitor da sala"

  Cenário: O texto tem no máximo 1.000 caracteres
    Dado que "lucas@aluno.edu" usa a avaliação avulsa
    Quando é enviada a avaliação avulsa do monitor "bruno@aluno.edu" com um texto de 1001 caracteres
    Então a ação na avaliação avulsa é recusada com a mensagem "A avaliação tem no máximo 1000 caracteres"

  # RN003
  Cenário: Uma avaliação avulsa por mês em cada sala
    Dado que "lucas@aluno.edu" já enviou neste mês a avaliação avulsa "Primeira avaliação."
    E que "lucas@aluno.edu" usa a avaliação avulsa
    Quando é enviada a avaliação avulsa do monitor "bruno@aluno.edu" com o texto "Segunda avaliação."
    Então a ação na avaliação avulsa é recusada com uma mensagem que começa com "Você já enviou uma avaliação avulsa nesta sala neste mês"

  Cenário: O limite é por aluno
    Dado que "lucas@aluno.edu" já enviou neste mês a avaliação avulsa "Avaliação do Lucas."
    E que "ana@aluno.edu" usa a avaliação avulsa
    Quando é enviada a avaliação avulsa do monitor "bruno@aluno.edu" com o texto "Avaliação da Ana."
    Então a ação na avaliação avulsa é concluída
    E a sala tem 2 avaliações avulsas na situação "ENVIADA"

  Cenário: Excluir não libera outra avaliação no mesmo mês
    Dado que "lucas@aluno.edu" já enviou neste mês a avaliação avulsa "Primeira avaliação."
    E que "lucas@aluno.edu" usa a avaliação avulsa
    E que a avaliação avulsa "Primeira avaliação." foi excluída pelo autor
    Quando é enviada a avaliação avulsa do monitor "bruno@aluno.edu" com o texto "Segunda avaliação."
    Então a ação na avaliação avulsa é recusada com uma mensagem que começa com "Você já enviou uma avaliação avulsa nesta sala neste mês"

  # RN008 e RN009
  Cenário: A professora da sala lê a avaliação sem o autor
    Dado que "lucas@aluno.edu" já enviou neste mês a avaliação avulsa "Explica bem."
    E que "helena@ajudanois.edu" usa a avaliação avulsa
    Quando as avaliações avulsas da sala são lidas
    Então a leitura traz 1 avaliação avulsa de "Aluno anônimo" com o texto "Explica bem."
    E o autor da avaliação avulsa lida não pode ser obtido

  Cenário: A coordenação lê as avaliações da sala
    Dado que "lucas@aluno.edu" já enviou neste mês a avaliação avulsa "Explica bem."
    E que "coordenacao@ajudanois.edu" usa a avaliação avulsa
    Quando as avaliações avulsas da sala são lidas
    Então a leitura traz 1 avaliação avulsa de "Aluno anônimo" com o texto "Explica bem."

  Cenário: O monitor avaliado não lê as avaliações sobre si
    Dado que "lucas@aluno.edu" já enviou neste mês a avaliação avulsa "Explica bem."
    E que "bruno@aluno.edu" usa a avaliação avulsa
    Quando as avaliações avulsas da sala são lidas
    Então a ação na avaliação avulsa é negada por falta de autorização

  Cenário: Professor de outra sala não lê
    Dado que "lucas@aluno.edu" já enviou neste mês a avaliação avulsa "Explica bem."
    E que "ricardo@ajudanois.edu" usa a avaliação avulsa
    Quando as avaliações avulsas da sala são lidas
    Então a ação na avaliação avulsa é negada por falta de autorização

  # RN010
  Cenário: O aluno edita a própria avaliação
    Dado que "lucas@aluno.edu" já enviou neste mês a avaliação avulsa "Explica bem."
    E que "lucas@aluno.edu" usa a avaliação avulsa
    Quando a avaliação avulsa "Explica bem." é editada para "Explica muito bem."
    Então a ação na avaliação avulsa é concluída
    E a sala tem 1 avaliação avulsa na situação "EDITADA"
    E a avaliação avulsa da sala tem o texto "Explica muito bem."

  Cenário: Só o autor edita a avaliação
    Dado que "lucas@aluno.edu" já enviou neste mês a avaliação avulsa "Explica bem."
    E que "ana@aluno.edu" usa a avaliação avulsa
    Quando a avaliação avulsa "Explica bem." é editada para "Não explica nada."
    Então a ação na avaliação avulsa é negada por falta de autorização

  Cenário: A avaliação excluída aparece para quem lê sem texto
    Dado que "lucas@aluno.edu" já enviou neste mês a avaliação avulsa "Explica bem."
    E que "lucas@aluno.edu" usa a avaliação avulsa
    Quando a avaliação avulsa "Explica bem." é excluída
    E que "helena@ajudanois.edu" usa a avaliação avulsa
    E as avaliações avulsas da sala são lidas
    Então a leitura traz 1 avaliação avulsa de "Aluno anônimo" com o texto ""
    E a sala tem 1 avaliação avulsa na situação "EXCLUIDA"

  Cenário: A avaliação excluída não é mais editada
    Dado que "lucas@aluno.edu" já enviou neste mês a avaliação avulsa "Explica bem."
    E que "lucas@aluno.edu" usa a avaliação avulsa
    E que a avaliação avulsa "Explica bem." foi excluída pelo autor
    Quando a avaliação avulsa "Explica bem." é editada para "Mudei de ideia."
    Então a ação na avaliação avulsa é negada por falta de autorização

  # RN011
  Cenário: O aluno oculta a avaliação da própria lista
    Dado que "lucas@aluno.edu" já enviou neste mês a avaliação avulsa "Explica bem."
    E que "lucas@aluno.edu" usa a avaliação avulsa
    Quando a avaliação avulsa "Explica bem." é ocultada
    Então a ação na avaliação avulsa é concluída
    E o aluno vê 0 avaliações avulsas na própria lista
    E a sala tem 1 avaliação avulsa na situação "ENVIADA"

  Cenário: Ocultar não pode ser desfeito nem repetido
    Dado que "lucas@aluno.edu" já enviou neste mês a avaliação avulsa "Explica bem."
    E que "lucas@aluno.edu" usa a avaliação avulsa
    E que a avaliação avulsa "Explica bem." foi ocultada pelo autor
    Quando a avaliação avulsa "Explica bem." é ocultada
    Então a ação na avaliação avulsa é negada por falta de autorização

  # RN012
  Cenário: A sala arquivada não recebe avaliações novas
    Dado que a sala da avaliação avulsa foi arquivada
    E que "lucas@aluno.edu" usa a avaliação avulsa
    Quando é enviada a avaliação avulsa do monitor "bruno@aluno.edu" com o texto "Explica bem."
    Então a ação na avaliação avulsa é recusada com a mensagem "A sala não está ativa: as avaliações ficam só para leitura"

  Cenário: Na sala arquivada as avaliações não são editadas, mas continuam para leitura
    Dado que "lucas@aluno.edu" já enviou neste mês a avaliação avulsa "Explica bem."
    E que a sala da avaliação avulsa foi arquivada
    E que "lucas@aluno.edu" usa a avaliação avulsa
    Quando a avaliação avulsa "Explica bem." é editada para "Explica muito bem."
    Então a ação na avaliação avulsa é negada por falta de autorização
    E a sala tem 1 avaliação avulsa na situação "ENVIADA"

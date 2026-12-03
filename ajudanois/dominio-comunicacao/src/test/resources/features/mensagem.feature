# language: pt
Funcionalidade: Mensagens do canal de comunicação (F07)
  Para conversar com as pessoas das minhas salas
  Como participante de uma conversa
  Quero enviar, responder, editar, excluir, ocultar e ler mensagens

  Contexto:
    Dado a sala 1, ativa, da professora "helena@ajudanois.edu" com os alunos "ana@aluno.edu, bruno@aluno.edu, lucas@aluno.edu"
    E a conversa individual de "ana@aluno.edu" com "bruno@aluno.edu"
    E o chat da sala 1

  Cenário: Enviar mensagem individual avisa a outra pessoa por e-mail (RN005, RN014)
    Dado que "ana@aluno.edu" está escrevendo com o papel "ALUNO"
    Quando envio "  Bruno, você fez a lista 3?  " na conversa individual
    Então a última mensagem tem o texto "Bruno, você fez a lista 3?"
    E "bruno@aluno.edu" recebe um e-mail com o link da conversa

  Cenário: Mensagem só com espaços e sem anexo (RN005)
    Dado que "ana@aluno.edu" está escrevendo com o papel "ALUNO"
    Quando envio "   " na conversa individual
    Então a mensagem é recusada com a mensagem "A mensagem precisa ter texto ou anexo"

  Cenário: Texto longo demais (RN005)
    Dado que "ana@aluno.edu" está escrevendo com o papel "ALUNO"
    Quando envio um texto com 2001 caracteres na conversa individual
    Então a mensagem é recusada com a mensagem "O texto da mensagem tem no máximo 2.000 caracteres"

  Cenário: Mensagem só com anexo (RN005)
    Dado que "ana@aluno.edu" está escrevendo com o papel "ALUNO"
    Quando envio só o anexo "lista-3.pdf" com 2 MB na conversa individual
    Então a última mensagem tem o anexo "lista-3.pdf"

  Cenário: Anexo maior que 10 MB (RN005)
    Dado que "ana@aluno.edu" está escrevendo com o papel "ALUNO"
    Quando envio só o anexo "video.mp4" com 11 MB na conversa individual
    Então a mensagem é recusada com a mensagem "O anexo tem no máximo 10 MB"

  Cenário: Responder no chat da sala avisa o autor da original (RN006, RN014)
    Dado que "lucas@aluno.edu" está escrevendo com o papel "ALUNO"
    E envio "Professora, a prova é com consulta?" no chat da sala
    E que "helena@ajudanois.edu" está escrevendo com o papel "PROFESSOR"
    Quando respondo a última mensagem com "Não, Lucas."
    Então a última mensagem responde a mensagem anterior
    E "lucas@aluno.edu" recebe um e-mail com o link da conversa

  Cenário: Mensagem no chat da sala sem resposta não manda e-mail (RN014)
    Dado que "lucas@aluno.edu" está escrevendo com o papel "ALUNO"
    Quando envio "Bom dia, turma!" no chat da sala
    Então ninguém recebe e-mail da mensagem

  Cenário: O autor edita a mensagem e as leituras são zeradas (RN007)
    Dado que "ana@aluno.edu" está escrevendo com o papel "ALUNO"
    E envio "Oi Bruno" na conversa individual
    E que "bruno@aluno.edu" está escrevendo com o papel "ALUNO"
    E marco a conversa individual como lida
    E que "ana@aluno.edu" está escrevendo com o papel "ALUNO"
    Quando edito a última mensagem para "Oi, Bruno!"
    Então a última mensagem tem o texto "Oi, Bruno!" e aparece como editada
    E a última mensagem não foi lida por "bruno@aluno.edu"

  Cenário: Só o autor edita a mensagem (RN007)
    Dado que "ana@aluno.edu" está escrevendo com o papel "ALUNO"
    E envio "Oi Bruno" na conversa individual
    E que "bruno@aluno.edu" está escrevendo com o papel "ALUNO"
    Quando edito a última mensagem para "Oi Ana"
    Então a mensagem é recusada com a mensagem "Só o autor edita a mensagem"

  Cenário: Excluir deixa "Mensagem apagada" no lugar (RN008)
    Dado que "ana@aluno.edu" está escrevendo com o papel "ALUNO"
    E envio "Mensagem errada" na conversa individual
    Quando excluo a última mensagem
    Então a última mensagem está "APAGADA" e sem texto

  Cenário: Só o autor exclui a mensagem (RN008)
    Dado que "ana@aluno.edu" está escrevendo com o papel "ALUNO"
    E envio "Oi Bruno" na conversa individual
    E que "bruno@aluno.edu" está escrevendo com o papel "ALUNO"
    Quando excluo a última mensagem
    Então a mensagem é recusada com a mensagem "Só o autor exclui a mensagem"

  Cenário: Ler a conversa individual marca as mensagens do outro como lidas (RN009, RN010)
    Dado que "ana@aluno.edu" está escrevendo com o papel "ALUNO"
    E envio "Oi Bruno" na conversa individual
    E envio "Tudo bem?" na conversa individual
    E que "bruno@aluno.edu" está escrevendo com o papel "ALUNO"
    Quando marco a conversa individual como lida
    Então as 2 mensagens foram lidas por "bruno@aluno.edu"

  Cenário: A professora oculta uma mensagem do chat da sala (RN011)
    Dado que "lucas@aluno.edu" está escrevendo com o papel "ALUNO"
    E envio "Alguém tem a prova do ano passado?" no chat da sala
    E que "helena@ajudanois.edu" está escrevendo com o papel "PROFESSOR"
    Quando oculto a última mensagem
    Então a última mensagem está "OCULTADA" e sem texto

  Cenário: Aluno não oculta mensagens (RN011)
    Dado que "lucas@aluno.edu" está escrevendo com o papel "ALUNO"
    E envio "Bom dia" no chat da sala
    E que "ana@aluno.edu" está escrevendo com o papel "ALUNO"
    Quando oculto a última mensagem
    Então a mensagem é recusada com a mensagem "Só professores e coordenadores ocultam mensagens"

  Cenário: Mensagem individual não é ocultada (RN011)
    Dado que "ana@aluno.edu" está escrevendo com o papel "ALUNO"
    E envio "Oi Bruno" na conversa individual
    E que "coordenacao@ajudanois.edu" está escrevendo com o papel "COORDENADOR"
    Quando oculto a última mensagem
    Então a mensagem é recusada por falta de autorização

  Cenário: Sala arquivada não recebe mensagens no chat (RN012)
    Dado que "ana@aluno.edu" está escrevendo com o papel "ALUNO"
    E que a sala 1 foi arquivada
    Quando envio "Ainda dá tempo?" no chat da sala
    Então a mensagem é recusada com a mensagem "A conversa está somente para leitura"

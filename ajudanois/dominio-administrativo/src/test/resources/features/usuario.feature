# language: pt
Funcionalidade: Gerenciar usuários (F09)
  Para que só entre na plataforma quem a coordenação autorizou
  Como coordenador
  Quero autorizar e-mails, gerenciar convites, remover usuários e definir as matérias dos professores

  Contexto:
    Dado que sou o coordenador "coordenacao@ajudanois.edu"

  Cenário: Autorizar vários e-mails de uma vez (RN002)
    Quando eu autorizo os e-mails "ana@aluno.edu, bruno@aluno.edu" como "ALUNO"
    Então os e-mails aceitos são "ana@aluno.edu, bruno@aluno.edu"
    E o usuário "ana@aluno.edu" fica com a situação "CONVITE_PENDENTE"
    E o usuário "ana@aluno.edu" tem um convite que vale por 7 dias

  Cenário: E-mails inválidos, repetidos ou já autorizados são recusados com o motivo (RN002)
    Dado que existe o usuário ativo "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu autorizo os e-mails "ana@aluno.edu, nao-e-email, ana@aluno.edu, lucas@aluno.edu" como "ALUNO"
    Então os e-mails aceitos são "ana@aluno.edu"
    E o e-mail "nao-e-email" é recusado com o motivo "E-mail inválido"
    E o e-mail "ana@aluno.edu" é recusado com o motivo "E-mail repetido na lista"
    E o e-mail "lucas@aluno.edu" é recusado com o motivo "E-mail já autorizado"

  Cenário: Só o coordenador autoriza e-mails (RN002)
    Dado que sou o professor "helena@ajudanois.edu"
    Quando eu tento autorizar os e-mails "ana@aluno.edu" como "ALUNO"
    Então a ação é negada por falta de autorização

  Cenário: Só professor tem matérias (RN002)
    Quando eu tento autorizar os e-mails "ana@aluno.edu" como "ALUNO" com as matérias "00008"
    Então a ação é rejeitada com a mensagem "Só professor tem matérias que leciona"

  Cenário: Reenviar o convite pendente (RN003)
    Dado que existe o usuário pendente "ana@aluno.edu" com o papel "ALUNO"
    Quando eu reenvio o convite de "ana@aluno.edu"
    Então o usuário "ana@aluno.edu" tem um convite que vale por 7 dias
    E o histórico de "ana@aluno.edu" termina com "Convite reenviado"

  Cenário: Cancelar o convite retira o e-mail da lista (RN003)
    Dado que existe o usuário pendente "ana@aluno.edu" com o papel "ALUNO"
    Quando eu cancelo o convite de "ana@aluno.edu"
    Então o usuário "ana@aluno.edu" não existe mais

  Cenário: Primeiro acesso do aluno (RN004 e RN005)
    Dado que existe o usuário pendente "ana@aluno.edu" com o papel "ALUNO"
    Quando "ana@aluno.edu" faz o primeiro acesso com o nome "Ana Souza", a matrícula "2024100011" e a senha "senha-segura"
    Então o usuário "ana@aluno.edu" fica com a situação "ATIVO"
    E a senha de "ana@aluno.edu" fica guardada codificada

  Cenário: Primeiro acesso sem aceite de e-mails mantém o convite pendente (EX01 R001)
    Dado que existe o usuário pendente "ana@aluno.edu" com o papel "ALUNO"
    Quando "ana@aluno.edu" tenta o primeiro acesso sem aceitar notificações
    Então a ação é rejeitada com a mensagem "É preciso aceitar receber notificações por e-mail para criar a conta"
    E o convite de "ana@aluno.edu" continua pendente

  Cenário: A senha tem no mínimo 8 caracteres (RN004)
    Dado que existe o usuário pendente "ana@aluno.edu" com o papel "ALUNO"
    Quando "ana@aluno.edu" faz o primeiro acesso com o nome "Ana Souza", a matrícula "2024100011" e a senha "curta"
    Então a ação é rejeitada com a mensagem "A senha tem no mínimo 8 caracteres"

  Cenário: O aluno precisa informar a matrícula (RN005)
    Dado que existe o usuário pendente "ana@aluno.edu" com o papel "ALUNO"
    Quando "ana@aluno.edu" faz o primeiro acesso com o nome "Ana Souza", a matrícula "" e a senha "senha-segura"
    Então a ação é rejeitada com a mensagem "O aluno informa a matrícula no primeiro acesso"

  Cenário: A matrícula é única (RN005)
    Dado que existe o usuário ativo "lucas@aluno.edu" com o papel "ALUNO" e a matrícula "2024100011"
    E que existe o usuário pendente "ana@aluno.edu" com o papel "ALUNO"
    Quando "ana@aluno.edu" faz o primeiro acesso com o nome "Ana Souza", a matrícula "2024100011" e a senha "senha-segura"
    Então a ação é rejeitada com a mensagem "Já existe um usuário com essa matrícula"

  Cenário: O convite vencido não serve para o primeiro acesso (RN003)
    Dado que existe o usuário pendente "ana@aluno.edu" com o papel "ALUNO" e o convite vencido
    Quando "ana@aluno.edu" faz o primeiro acesso com o nome "Ana Souza", a matrícula "2024100011" e a senha "senha-segura"
    Então a ação é rejeitada com a mensagem "O link de primeiro acesso venceu. Peça à coordenação para reenviar o convite"

  Cenário: Remover um usuário mantém o histórico (RN006)
    Dado que existe o usuário ativo "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu removo o usuário "lucas@aluno.edu"
    Então o usuário "lucas@aluno.edu" fica com a situação "REMOVIDO"
    E o histórico de "lucas@aluno.edu" termina com "Acesso removido"

  Cenário: Autorizar de novo um e-mail removido recupera o histórico (RN006)
    Dado que existe o usuário ativo "lucas@aluno.edu" com o papel "ALUNO"
    E que eu removi o usuário "lucas@aluno.edu"
    Quando eu autorizo os e-mails "lucas@aluno.edu" como "ALUNO"
    Então o usuário "lucas@aluno.edu" fica com a situação "ATIVO"
    E o histórico de "lucas@aluno.edu" tem 3 alterações

  Cenário: O papel não muda numa nova autorização (RN002)
    Dado que existe o usuário ativo "lucas@aluno.edu" com o papel "ALUNO"
    E que eu removi o usuário "lucas@aluno.edu"
    Quando eu autorizo os e-mails "lucas@aluno.edu" como "PROFESSOR"
    Então o e-mail "lucas@aluno.edu" é recusado com o motivo "E-mail removido com outro papel; o papel não pode ser alterado"

  Cenário: O coordenador não remove a si mesmo (RN007)
    Dado que existe o usuário ativo "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu removo o usuário "coordenacao@ajudanois.edu"
    Então a ação é rejeitada com a mensagem "Nenhum coordenador remove a si mesmo"

  Cenário: O último coordenador ativo não pode ser removido (RN007)
    Dado que existe o usuário ativo "outra@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu removo o usuário "outra@ajudanois.edu"
    Então a ação é rejeitada com a mensagem "O último coordenador ativo não pode ser removido"

  Cenário: O único professor de uma matéria não pode ser removido (RN006)
    Dado que existe o professor "helena@ajudanois.edu" com as matérias "00008"
    Quando eu removo o usuário "helena@ajudanois.edu"
    Então a ação é rejeitada com a mensagem "O professor é o único da matéria 00008 e não pode sair dela até outro professor ser alocado"

  Cenário: Alterar as matérias do professor (RN011)
    Dado que existe o professor "helena@ajudanois.edu" com as matérias "00008"
    E que existe o professor "ricardo@ajudanois.edu" com as matérias "00008"
    Quando eu altero as matérias de "helena@ajudanois.edu" para "00010, 00011"
    Então o professor "helena@ajudanois.edu" leciona "00010, 00011"
    E o histórico de "helena@ajudanois.edu" termina com "Matérias alteradas: 00010, 00011"

  Cenário: A matéria precisa continuar com pelo menos um professor (RN011)
    Dado que existe o professor "helena@ajudanois.edu" com as matérias "00008"
    Quando eu altero as matérias de "helena@ajudanois.edu" para ""
    Então a ação é rejeitada com a mensagem "O professor é o único da matéria 00008 e não pode sair dela até outro professor ser alocado"

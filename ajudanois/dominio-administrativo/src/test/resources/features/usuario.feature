# language: pt
Funcionalidade: Gerenciar usuários (F09)
  Para que só entre na plataforma quem a coordenação autorizou
  Como coordenador
  Quero adicionar usuários, gerenciar convites, remover usuários e definir as matérias dos professores

  Contexto:
    Dado que sou o coordenador "coordenacao@ajudanois.edu"

  Cenário: Adicionar um aluno com nome e matrícula (RN002)
    Quando eu adiciono o aluno "ana@aluno.edu" com o nome "Ana Souza" e a matrícula "2024100011"
    Então o usuário "ana@aluno.edu" fica com a situação "CONVITE_PENDENTE"
    E o usuário "ana@aluno.edu" tem o nome "Ana Souza" e a matrícula "2024100011"
    E "ana@aluno.edu" recebe por e-mail o convite de primeiro acesso

  Cenário: E-mail já autorizado é recusado (RN002)
    Dado que existe o usuário ativo "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu adiciono o aluno "lucas@aluno.edu" com o nome "Lucas Lima" e a matrícula "2024100010"
    Então a ação é rejeitada com a mensagem "E-mail já autorizado"

  Cenário: O aluno precisa ter matrícula (RN002)
    Quando eu adiciono o aluno "ana@aluno.edu" com o nome "Ana Souza" e a matrícula ""
    Então a ação é rejeitada com a mensagem "Informe a matrícula do aluno"

  Cenário: A matrícula é única (RN002)
    Dado que existe o usuário ativo "lucas@aluno.edu" com o papel "ALUNO" e a matrícula "2024100011"
    Quando eu adiciono o aluno "ana@aluno.edu" com o nome "Ana Souza" e a matrícula "2024100011"
    Então a ação é rejeitada com a mensagem "Já existe um usuário com essa matrícula"

  Cenário: Só o coordenador adiciona usuários (RN002)
    Dado que sou o professor "helena@ajudanois.edu"
    Quando eu adiciono o aluno "ana@aluno.edu" com o nome "Ana Souza" e a matrícula "2024100011"
    Então a ação é negada por falta de autorização

  Cenário: Só professor tem matérias (RN002)
    Quando eu adiciono "ana@aluno.edu" como "ALUNO" com o nome "Ana Souza", a matrícula "2024100011" e as matérias "00008"
    Então a ação é rejeitada com a mensagem "Só professor tem matérias que leciona"

  Cenário: Reenviar o convite pendente (RN003)
    Dado que existe o usuário pendente "ana@aluno.edu" com o papel "ALUNO"
    Quando eu reenvio o convite de "ana@aluno.edu"
    Então o histórico de "ana@aluno.edu" termina com "Convite reenviado"
    E "ana@aluno.edu" recebe por e-mail o convite de primeiro acesso

  Cenário: Cancelar o convite retira o e-mail da lista (RN003)
    Dado que existe o usuário pendente "ana@aluno.edu" com o papel "ALUNO"
    Quando eu cancelo o convite de "ana@aluno.edu"
    Então o usuário "ana@aluno.edu" não existe mais

  Cenário: Primeiro acesso: a pessoa só cria a senha (RN004)
    Dado que existe o usuário pendente "ana@aluno.edu" com o papel "ALUNO"
    Quando "ana@aluno.edu" faz o primeiro acesso com a senha "senha-segura"
    Então o usuário "ana@aluno.edu" fica com a situação "ATIVO"
    E a senha de "ana@aluno.edu" fica guardada codificada

  Cenário: A senha tem no mínimo 8 caracteres (RN004)
    Dado que existe o usuário pendente "ana@aluno.edu" com o papel "ALUNO"
    Quando "ana@aluno.edu" faz o primeiro acesso com a senha "curta"
    Então a ação é rejeitada com a mensagem "A senha tem no mínimo 8 caracteres"

  Cenário: Remover um usuário mantém o histórico (RN006)
    Dado que existe o usuário ativo "lucas@aluno.edu" com o papel "ALUNO"
    Quando eu removo o usuário "lucas@aluno.edu"
    Então o usuário "lucas@aluno.edu" fica com a situação "REMOVIDO"
    E o histórico de "lucas@aluno.edu" termina com "Acesso removido"

  Cenário: Autorizar de novo um e-mail removido recupera o histórico (RN006)
    Dado que existe o usuário ativo "lucas@aluno.edu" com o papel "ALUNO"
    E que eu removi o usuário "lucas@aluno.edu"
    Quando eu adiciono o aluno "lucas@aluno.edu" com o nome "Lucas Lima" e a matrícula "2024100010"
    Então o usuário "lucas@aluno.edu" fica com a situação "CONVITE_PENDENTE"
    E "lucas@aluno.edu" recebe por e-mail o convite de primeiro acesso
    E o histórico de "lucas@aluno.edu" tem 3 alterações

  Cenário: O papel não muda numa nova autorização (RN002)
    Dado que existe o usuário ativo "lucas@aluno.edu" com o papel "ALUNO"
    E que eu removi o usuário "lucas@aluno.edu"
    Quando eu adiciono "lucas@aluno.edu" como "PROFESSOR" com o nome "Lucas Lima", a matrícula "" e as matérias ""
    Então a ação é rejeitada com a mensagem "E-mail removido com outro papel; o papel não pode ser alterado"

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

  Cenário: Alterar as matérias do professor muda os professores da matéria (RN011)
    Dado que existe o professor "helena@ajudanois.edu" com as matérias "00008"
    E que existe o professor "ricardo@ajudanois.edu" com as matérias "00008"
    E que existem as matérias ativas "00010, 00011" com o professor "ana@ajudanois.edu"
    Quando eu altero as matérias de "helena@ajudanois.edu" para "00010, 00011"
    Então o professor "helena@ajudanois.edu" leciona "00010, 00011"
    E a matéria "00008" fica só com o professor "ricardo@ajudanois.edu"
    E o histórico de "helena@ajudanois.edu" termina com "Matérias alteradas: 00010, 00011"

  Cenário: Só matérias ativas são adicionadas ao professor (RN011)
    Dado que existe o professor "helena@ajudanois.edu" com as matérias "00008"
    E que existe a matéria arquivada "00030" com o professor "ricardo@ajudanois.edu"
    Quando eu altero as matérias de "helena@ajudanois.edu" para "00008, 00030"
    Então a ação é rejeitada com a mensagem "A matéria 00030 não existe ou está arquivada"

  Cenário: Professor em sala ativa não sai da matéria (RN011)
    Dado que existe o professor "helena@ajudanois.edu" com as matérias "00008"
    E que existe o professor "ricardo@ajudanois.edu" com as matérias "00008"
    E que o professor "helena@ajudanois.edu" está na sala ativa "Algoritmos · Turma A" da matéria "00008"
    Quando eu altero as matérias de "helena@ajudanois.edu" para ""
    Então a ação é rejeitada com a mensagem "helena@ajudanois.edu não pode ser retirado da matéria porque participa das salas ativas: Algoritmos · Turma A"

  Cenário: O professor removido sai das matérias que leciona (RN006)
    Dado que existe o professor "helena@ajudanois.edu" com as matérias "00008"
    E que existe o professor "ricardo@ajudanois.edu" com as matérias "00008"
    Quando eu removo o usuário "helena@ajudanois.edu"
    Então o usuário "helena@ajudanois.edu" fica com a situação "REMOVIDO"
    E a matéria "00008" fica só com o professor "ricardo@ajudanois.edu"
    E é publicado o evento de saída das salas para "helena@ajudanois.edu"

  Cenário: Professor em sala ativa não pode ser removido (RN006)
    Dado que existe o professor "helena@ajudanois.edu" com as matérias "00008"
    E que existe o professor "ricardo@ajudanois.edu" com as matérias "00008"
    E que o professor "helena@ajudanois.edu" está na sala ativa "Algoritmos · Turma A" da matéria "00008"
    Quando eu removo o usuário "helena@ajudanois.edu"
    Então a ação é rejeitada com a mensagem "helena@ajudanois.edu não pode ser retirado da matéria porque participa das salas ativas: Algoritmos · Turma A"

  Cenário: A matéria precisa continuar com pelo menos um professor (RN011)
    Dado que existe o professor "helena@ajudanois.edu" com as matérias "00008"
    Quando eu altero as matérias de "helena@ajudanois.edu" para ""
    Então a ação é rejeitada com a mensagem "O professor é o único da matéria 00008 e não pode sair dela até outro professor ser alocado"

  Cenário: O coordenador inicial já nasce ativo ao criar o site (RN008)
    Quando o site é criado
    Então o usuário "coord@email.com" fica com a situação "ATIVO"
    E "coord@email.com" entra com a senha "senha"

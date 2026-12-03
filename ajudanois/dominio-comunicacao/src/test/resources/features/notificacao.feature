# language: pt
Funcionalidade: Aceite e envio de notificações por e-mail (EX01)

  Cenário: Registrar o aceite uma única vez (R001 e R002)
    Dado que Ana ainda não aceitou receber notificações
    Quando Ana registra seu aceite duas vezes
    Então a consulta de Ana mostra a data do primeiro aceite
    E o aceite foi gravado uma única vez

  Cenário: Entregar o conteúdo e o link do evento (R003 e R004)
    Dado que Ana está ativa e aceitou receber notificações
    Quando chega um evento de comunicado publicado para Ana
    Então Ana recebe um único e-mail com o assunto "Comunicado publicado"
    E o texto é "A lista de revisão está disponível." e o link é "/sala/postagem/3/visualizacao"

  Cenário: Filtrar usuário ativo sem aceite (R002 e R003)
    Dado que Ana está ativa e ainda não aceitou receber notificações
    Quando chega um evento de comunicado publicado para Ana
    Então nenhum e-mail é enviado

  Cenário: Filtrar usuário removido mesmo com aceite (R002 e R003)
    Dado que Ana foi removida após aceitar as notificações
    Quando chega um evento de comunicado publicado para Ana
    Então nenhum e-mail é enviado

  Cenário: Entregar convite antes do aceite (R005)
    Dado que Ana ainda não aceitou receber notificações
    Quando chega um evento de convite de primeiro acesso para Ana
    Então Ana recebe um único e-mail com o assunto "Convite de primeiro acesso"
    E o texto é "Conclua seu cadastro." e o link é "/primeiro-acesso?email=ana%40aluno.edu&codigo=convite"

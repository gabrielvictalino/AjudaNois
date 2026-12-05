# language: pt
Funcionalidade: Conversas do canal de comunicação (F07)
  Para falar com as pessoas das minhas salas
  Como participante de uma sala
  Quero abrir conversas individuais, o chat da sala e os comentários das postagens

  Contexto:
    Dado a sala ativa 1 com a professora "helena@ajudanois.edu", o monitor "carla@aluno.edu" e os alunos "ana@aluno.edu, bruno@aluno.edu"
    E a sala ativa 2 com a professora "ricardo@ajudanois.edu" e os alunos "lucas@aluno.edu"

  Cenário: Aluno inicia conversa individual com um colega da sala (RN001, RN002)
    Dado que "ana@aluno.edu" usa o sistema com o papel "ALUNO"
    Quando inicio a conversa individual com "bruno@aluno.edu"
    Então existe 1 conversa individual entre "ana@aluno.edu" e "bruno@aluno.edu"

  Cenário: A conversa de um par de pessoas é única (RN002)
    Dado que "ana@aluno.edu" usa o sistema com o papel "ALUNO"
    E inicio a conversa individual com "bruno@aluno.edu"
    E que "bruno@aluno.edu" usa o sistema com o papel "ALUNO"
    Quando inicio a conversa individual com "ana@aluno.edu"
    Então existe 1 conversa individual entre "ana@aluno.edu" e "bruno@aluno.edu"
    E as duas pessoas caíram na mesma conversa

  Cenário: Ninguém conversa consigo mesmo (RN002)
    Dado que "ana@aluno.edu" usa o sistema com o papel "ALUNO"
    Quando inicio a conversa individual com "ana@aluno.edu"
    Então a conversa é recusada com a mensagem "Ninguém conversa individualmente consigo mesmo"

  Cenário: Só conversa quem tem uma sala ativa em comum (RN002)
    Dado que "ana@aluno.edu" usa o sistema com o papel "ALUNO"
    Quando inicio a conversa individual com "lucas@aluno.edu"
    Então a conversa é recusada com a mensagem "Vocês precisam participar de uma mesma sala ativa para conversar"

  Cenário: Uma terceira pessoa não lê a conversa individual dos outros (RN002)
    Dado que "ana@aluno.edu" usa o sistema com o papel "ALUNO"
    E inicio a conversa individual com "bruno@aluno.edu"
    E que "carla@aluno.edu" usa o sistema com o papel "ALUNO"
    Quando abro a última conversa
    Então a conversa é recusada por falta de autorização

  Cenário: O chat da sala é único e todos os participantes escrevem nele (RN004)
    Dado que "bruno@aluno.edu" usa o sistema com o papel "ALUNO"
    Quando abro o chat da sala 1
    E que "helena@ajudanois.edu" usa o sistema com o papel "PROFESSOR"
    E abro o chat da sala 1
    Então existe 1 chat da sala 1
    E posso escrever e moderar na última conversa

  Cenário: Quem não participa da sala não abre o chat dela (RN004, RN013)
    Dado que "lucas@aluno.edu" usa o sistema com o papel "ALUNO"
    Quando abro o chat da sala 1
    Então a conversa é recusada com a mensagem "Você não participa desta sala"

  Cenário: O coordenador lê e modera o chat, mas não escreve nele (RN004, RN011)
    Dado que "coordenacao@ajudanois.edu" usa o sistema com o papel "COORDENADOR"
    Quando abro o chat da sala 1
    Então posso ler e moderar a última conversa, mas não escrever

  Cenário: Aluno não modera o chat da sala (RN011)
    Dado que "ana@aluno.edu" usa o sistema com o papel "ALUNO"
    Quando abro o chat da sala 1
    Então posso escrever na última conversa, mas não moderar

  Cenário: Conversa individual não é moderada (RN011)
    Dado que "helena@ajudanois.edu" usa o sistema com o papel "PROFESSOR"
    Quando inicio a conversa individual com "ana@aluno.edu"
    Então posso escrever na última conversa, mas não moderar

  Cenário: Sala arquivada deixa o chat somente para leitura (RN012)
    Dado que "ana@aluno.edu" usa o sistema com o papel "ALUNO"
    E abro o chat da sala 1
    Quando a sala 1 é arquivada
    Então posso ler a última conversa, mas não escrever

  Cenário: Sala excluída deixa o chat inacessível (RN012)
    Dado que "ana@aluno.edu" usa o sistema com o papel "ALUNO"
    E abro o chat da sala 1
    Quando a sala 1 é excluída
    E abro a última conversa
    Então a conversa é recusada por falta de autorização

  Cenário: Conversa individual sem sala ativa em comum fica somente para leitura (RN012)
    Dado que "ana@aluno.edu" usa o sistema com o papel "ALUNO"
    E inicio a conversa individual com "bruno@aluno.edu"
    Quando a sala 1 é arquivada
    Então posso ler a última conversa, mas não escrever

  Cenário: Quem sai da sala perde o acesso ao chat dela (RN013)
    Dado que "bruno@aluno.edu" usa o sistema com o papel "ALUNO"
    E abro o chat da sala 1
    Quando "bruno@aluno.edu" sai da sala 1
    E abro a última conversa
    Então a conversa é recusada por falta de autorização

  Cenário: Os comentários de uma postagem ficam numa conversa própria (RN003)
    Dado a sala 1 tem a postagem "7"
    E que "ana@aluno.edu" usa o sistema com o papel "ALUNO"
    Quando abro os comentários da postagem "7" da sala 1
    E abro os comentários da postagem "7" da sala 1
    Então existem 1 conversas de comentários da postagem "7"

  Cenário: Os comentários são de uma postagem da própria sala (RN003)
    Dado a sala 2 tem a postagem "8"
    E que "ana@aluno.edu" usa o sistema com o papel "ALUNO"
    Quando abro os comentários da postagem "8" da sala 1
    Então a conversa é recusada com a mensagem "A postagem não existe nesta sala"

  Cenário: Postagem que não existe não tem comentários (RN003)
    Dado que "ana@aluno.edu" usa o sistema com o papel "ALUNO"
    Quando abro os comentários da postagem "atividade-99" da sala 1
    Então a conversa é recusada com a mensagem "A postagem não existe nesta sala"

  Cenário: No comunicado para alunos específicos, comentam só eles e a equipe da sala (RN003)
    Dado a sala 1 tem o comunicado "9" para os alunos "ana@aluno.edu"
    E que "bruno@aluno.edu" usa o sistema com o papel "ALUNO"
    Quando abro os comentários da postagem "9" da sala 1
    Então a conversa é recusada com a mensagem "Só comenta quem pode ver a postagem"
    Dado que "carla@aluno.edu" usa o sistema com o papel "ALUNO"
    Quando abro os comentários da postagem "9" da sala 1
    Então existem 1 conversas de comentários da postagem "9"

  Cenário: Quem não vê o comunicado não lê os comentários dele (RN003)
    Dado a sala 1 tem o comunicado "9" para os alunos "ana@aluno.edu"
    E que "ana@aluno.edu" usa o sistema com o papel "ALUNO"
    E abro os comentários da postagem "9" da sala 1
    E que "bruno@aluno.edu" usa o sistema com o papel "ALUNO"
    Quando abro a última conversa
    Então a conversa é recusada por falta de autorização

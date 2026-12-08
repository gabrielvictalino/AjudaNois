// Gerado por gerar_regras.py a partir de funcionalidades_oficiais.md. Não edite à mão.
const REGRAS = {
 "F01": {
  "nome": "Gerenciamento de postagens",
  "regras": [
   {
    "cod": "RN001",
    "tit": "Permissão",
    "linhas": [
     "Somente o coordenador cria, altera, desativa e exclui tipos de postagem. Professores e monitores apenas escolhem um tipo ao publicar."
    ]
   },
   {
    "cod": "RN002",
    "tit": "Nome",
    "linhas": [
     "O nome é obrigatório, tem no máximo 40 caracteres e não pode se repetir, nem com o nome de um tipo já excluído. A comparação ignora diferenças de maiúsculas e minúsculas, acentos e espaços nas pontas: \"Aula\" e \" aula \" são o mesmo nome."
    ]
   },
   {
    "cod": "RN003",
    "tit": "Cor",
    "linhas": [
     "A cor é obrigatória e pode ser escolhida numa paleta ou num seletor livre. Ela é guardada em hexadecimal, no formato #RRGGBB. Dois tipos não podem ter a mesma cor: a cor de um tipo desativado continua ocupada, e a de um tipo excluído fica livre."
    ]
   },
   {
    "cod": "RN004",
    "tit": "Legibilidade",
    "linhas": [
     "A cor do texto sobre a etiqueta do tipo (preto ou branco) é escolhida automaticamente pelo contraste com a cor de fundo, para que o nome continue legível."
    ]
   },
   {
    "cod": "RN005",
    "tit": "Tipos do sistema",
    "linhas": [
     "Aula, Atividade, Comunicado, Material didático, Chamada, Avaliação e Extra já vêm cadastrados, cada um com uma cor padrão. Esses tipos são fixos: ninguém pode alterá-los, desativá-los nem excluí-los."
    ]
   },
   {
    "cod": "RN006",
    "tit": "Exclusão",
    "linhas": [
     "O coordenador pode excluir qualquer tipo personalizado, mesmo que ele tenha postagens. A exclusão pede confirmação e informa quantas postagens usam o tipo. As postagens já publicadas continuam na sala, exibindo o último nome e a última cor do tipo, com a indicação \"tipo excluído\". Depois da exclusão, não é mais possível criar postagens desse tipo, e o nome excluído continua reservado: nenhum tipo novo nem renomeado pode usá-lo."
    ]
   },
   {
    "cod": "RN007",
    "tit": "Desativação",
    "linhas": [
     "Um tipo personalizado pode ser desativado e reativado a qualquer momento. Um tipo desativado deixa de aparecer na hora de criar uma postagem, mas continua na lista de tipos. As postagens já publicadas continuam com o tipo, o nome e a cor dele."
    ]
   },
   {
    "cod": "RN008",
    "tit": "Alteração reflete nas postagens",
    "linhas": [
     "Alterar o nome ou a cor de um tipo personalizado muda a aparência de todas as postagens daquele tipo, inclusive as antigas. Postagens de tipos excluídos não são afetadas, porque mantêm o nome e a cor do momento da exclusão."
    ]
   },
   {
    "cod": "RN009",
    "tit": "Uso na publicação",
    "linhas": [
     "Toda postagem pertence a exatamente um tipo ativo no momento em que é publicada. Ao criar uma postagem personalizada, o autor escolhe um dos tipos personalizados ativos."
    ]
   }
  ]
 },
 "F02": {
  "nome": "Gerenciar processo seletivo",
  "regras": [
   {
    "cod": "RN001",
    "tit": "Permissão de gerenciamento",
    "linhas": [
     "Somente professores e coordenadores criam, alteram, cancelam e excluem processos seletivos. O coordenador gerencia qualquer processo. O professor gerencia apenas os processos das matérias que leciona de forma ativa (F09, F10) e só vê esses processos na lista. A matéria de um novo processo é escolhida entre as matérias ativas cadastradas na F10: uma matéria arquivada não aceita novos processos seletivos."
    ]
   },
   {
    "cod": "RN002",
    "tit": "Datas e vagas",
    "linhas": [
     "As inscrições não podem começar antes de hoje. Na alteração, isso só vale para uma nova data de início: a que já estava pode ter ficado para trás. A data de fim das inscrições não pode ser anterior à data de início. A quantidade de vagas é um número inteiro maior que zero e não limita os inscritos. Cada vaga é um lugar de monitor em uma sala: um monitor aprovado em duas salas ocupa duas vagas. As vagas não podem passar dos lugares livres para monitores nas salas escolhidas, somados às vagas já preenchidas no processo. A nota mínima, quando informada, fica entre 0 e 10."
    ]
   },
   {
    "cod": "RN003",
    "tit": "Inscrições abertas e finalizadas",
    "linhas": [
     "As inscrições ficam abertas desde a criação do processo, mesmo antes da data de início. Elas terminam de duas formas: quando passa a data de fim, ou quando o professor que gerencia o processo ou a coordenação finaliza as inscrições à mão. Depois disso, o processo fica \"Em avaliação\" até ser finalizado ou cancelado, e as inscrições não reabrem."
    ]
   },
   {
    "cod": "RN004",
    "tit": "Alteração",
    "linhas": [
     "Enquanto não houver inscritos, todos os campos podem ser alterados. Com inscritos, a matéria não pode mais mudar, e as vagas não podem ficar abaixo das que já foram preenchidas. Um processo finalizado ou cancelado não pode mais ser alterado."
    ]
   },
   {
    "cod": "RN005",
    "tit": "Exclusão e cancelamento",
    "linhas": [
     "Um processo que nunca recebeu inscrições pode ser excluído. Um processo com inscrições, mesmo que todas tenham sido canceladas, só pode ser cancelado, para preservar o histórico dos alunos. Ao cancelar, os candidatos são notificados por e-mail. Um processo finalizado não pode ser excluído nem cancelado, e um processo cancelado não é cancelado de novo."
    ]
   },
   {
    "cod": "RN006",
    "tit": "Salas do processo",
    "linhas": [
     "O professor escolhe uma ou mais salas ativas do Classroom da mesma matéria do processo, em que os monitores podem atuar. O professor só escolhe salas de que participa como professor, e o coordenador escolhe qualquer sala ativa da matéria. As salas já escolhidas continuam no processo mesmo que sejam arquivadas depois."
    ]
   },
   {
    "cod": "RN007",
    "tit": "Montagem do formulário",
    "linhas": [
     "O professor que gerencia o processo monta o formulário de inscrição. Cada pergunta tem enunciado (até 300 caracteres), tipo e indicação de obrigatória, e pode ser reordenada ou removida. O formulário salvo tem pelo menos uma pergunta. Um processo recém-criado começa sem formulário, e a página do processo avisa que ele precisa ser montado."
    ]
   },
   {
    "cod": "RN008",
    "tit": "Opções das perguntas",
    "linhas": [
     "Perguntas de múltipla escolha e de caixas de seleção têm pelo menos duas opções, sem opções repetidas nem em branco. As demais perguntas não têm opções."
    ]
   },
   {
    "cod": "RN009",
    "tit": "Bloqueio do formulário",
    "linhas": [
     "O formulário não pode ser editado enquanto houver pelo menos um aluno inscrito no processo. Inscrições canceladas não contam: se todos os inscritos cancelarem, o professor volta a poder editar. Cada vez que o formulário é salvo, ele ganha uma nova versão (F03, RN012). O formulário de um processo finalizado ou cancelado não muda mais."
    ]
   },
   {
    "cod": "RN010",
    "tit": "Avaliação dos candidatos",
    "linhas": [
     "O professor só aprova ou reprova candidatos quando o processo está \"Em avaliação\", e cada candidato é avaliado uma única vez. Ao avaliar, ele vê as respostas do formulário, os arquivos enviados e o histórico do candidato. Somente quem gerencia o processo vê esses dados. Cada sala em que o candidato é aprovado ocupa uma vaga, e as vagas preenchidas não podem passar das vagas do processo."
    ]
   },
   {
    "cod": "RN011",
    "tit": "Aprovação gera monitor",
    "linhas": [
     "Ao ser aprovado, o aluno passa a ser monitor da matéria do processo, no semestre do processo."
    ]
   },
   {
    "cod": "RN012",
    "tit": "Alocação nas salas",
    "linhas": [
     "Ao aprovar um candidato, o professor escolhe em quais salas do processo o monitor fica, sendo pelo menos uma. Ao ser alocado, o monitor passa a participar da sala (F04)."
    ]
   },
   {
    "cod": "RN013",
    "tit": "Máximo de monitores da sala",
    "linhas": [
     "Um monitor só pode ser alocado numa sala ativa que ainda não atingiu o seu máximo de monitores, definido no cadastro da sala (F04, RN005). Se uma das salas escolhidas estiver cheia, a aprovação inteira é recusada."
    ]
   },
   {
    "cod": "RN014",
    "tit": "Lista de espera",
    "linhas": [
     "Os candidatos reprovados formam a lista de espera do processo. Ela é apenas para consulta: o professor vê o nome e a matrícula de cada aluno, junto com os dados que ele enviou (disciplinas aprovadas, médias e respostas do formulário). O sistema não chama ninguém da lista automaticamente."
    ]
   },
   {
    "cod": "RN015",
    "tit": "Finalização",
    "linhas": [
     "O processo é finalizado quando está \"Em avaliação\" e todos os candidatos foram avaliados. Ao finalizar, todos os candidatos recebem por e-mail o resultado: os aprovados, a aprovação com as salas; os demais, que entraram na lista de espera."
    ]
   },
   {
    "cod": "RN016",
    "tit": "Busca e filtros",
    "linhas": [
     "Os processos podem ser buscados por título, nome ou código da matéria e filtrados pela situação."
    ]
   }
  ]
 },
 "F03": {
  "nome": "Executar processo seletivo",
  "regras": [
   {
    "cod": "RN001",
    "tit": "Envio do histórico por semestre",
    "linhas": [
     "Para se inscrever em qualquer processo seletivo, o aluno precisa ter enviado o histórico no semestre atual. Um histórico enviado num semestre deixa de valer quando o próximo começa, em 1º de janeiro ou em 1º de agosto, e o aluno precisa enviar um novo."
    ]
   },
   {
    "cod": "RN002",
    "tit": "Formato do arquivo",
    "linhas": [
     "Só é aceito o PDF do histórico emitido pela instituição, com texto selecionável. Se o arquivo não tiver a seção de disciplinas no formato esperado, o envio é recusado com uma mensagem explicando o motivo."
    ]
   },
   {
    "cod": "RN003",
    "tit": "Dono do histórico",
    "linhas": [
     "A matrícula que aparece no PDF precisa ser igual à matrícula do aluno que está enviando. Se for diferente, o envio é recusado."
    ]
   },
   {
    "cod": "RN004",
    "tit": "Extração",
    "linhas": [
     "De cada disciplina com situação \"Aprovado\", o sistema extrai o código, o nome e a média. As demais situações são descartadas. Se nenhuma disciplina aprovada for encontrada, o envio é recusado."
    ]
   },
   {
    "cod": "RN005",
    "tit": "Conferência pelo aluno",
    "linhas": [
     "Antes de salvar, o aluno vê a lista de disciplinas extraídas, com as médias, e confirma o envio."
    ]
   },
   {
    "cod": "RN006",
    "tit": "Reenvio",
    "linhas": [
     "O aluno pode reenviar o histórico dentro do mesmo semestre. O novo envio substitui o anterior, e as inscrições já feitas continuam valendo."
    ]
   },
   {
    "cod": "RN007",
    "tit": "Processos visíveis",
    "linhas": [
     "O aluno vê apenas os processos com inscrições abertas e aqueles em que se inscreveu, e pode buscá-los por título ou matéria."
    ]
   },
   {
    "cod": "RN008",
    "tit": "Requisitos para a inscrição",
    "linhas": [
     "Somente alunos se inscrevem, e só enquanto as inscrições estão abertas: desde a criação do processo, mesmo antes da data de início, até a data de fim ou até o professor ou a coordenação finalizar as inscrições (F02, RN003). O aluno precisa ter enviado o histórico do semestre atual (RN001), e o código da matéria do processo precisa estar entre as disciplinas aprovadas desse histórico. Se o processo tiver nota mínima, a média do aluno nessa disciplina precisa ser igual ou maior que ela. Um aluno que já é monitor ativo da matéria não pode se inscrever. Cada aluno se inscreve uma única vez em cada processo."
    ]
   },
   {
    "cod": "RN009",
    "tit": "Uma inscrição ativa por vez",
    "linhas": [
     "O aluno só pode ter uma inscrição ativa por vez, contando todos os processos seletivos. Se tentar se inscrever num segundo processo, o sistema recusa a inscrição e informa em qual processo ele já está inscrito. Inscrições canceladas e reprovadas não contam: o aluno reprovado pode se inscrever em outro processo que ainda esteja com inscrições abertas."
    ]
   },
   {
    "cod": "RN010",
    "tit": "Respostas do formulário",
    "linhas": [
     "Para concluir a inscrição, o aluno responde ao formulário do processo (F02, RN007). A inscrição só é enviada quando todas as perguntas obrigatórias foram respondidas."
    ]
   },
   {
    "cod": "RN011",
    "tit": "Arquivo nas respostas",
    "linhas": [
     "Perguntas de envio de arquivo aceitam somente PDF de até 5 MB. Outros formatos e arquivos maiores são recusados."
    ]
   },
   {
    "cod": "RN012",
    "tit": "Formulário alterado durante o preenchimento",
    "linhas": [
     "Se o professor editar o formulário enquanto um aluno está respondendo, a resposta desse aluno não é aceita ao ser enviada. O sistema avisa que o formulário foi alterado e mostra a versão nova para o aluno responder novamente."
    ]
   },
   {
    "cod": "RN013",
    "tit": "Acompanhamento da inscrição",
    "linhas": [
     "O aluno vê as próprias respostas e a situação da inscrição: inscrito, aguardando resultado, aprovado, reprovado ou cancelado. Quando aprovado, ele vê em quais salas foi alocado. Ele não vê as respostas nem o histórico dos outros candidatos."
    ]
   },
   {
    "cod": "RN014",
    "tit": "Cancelamento da inscrição",
    "linhas": [
     "O aluno pode cancelar a própria inscrição enquanto o processo não estiver finalizado nem cancelado, inclusive durante a avaliação, desde que ainda não tenha sido aprovado ou reprovado. Depois de cancelar, ele pode se inscrever de novo, desde que as inscrições ainda estejam abertas."
    ]
   }
  ]
 },
 "F04": {
  "nome": "Gerenciamento de salas",
  "regras": [
   {
    "cod": "RN001",
    "tit": "Permissão",
    "linhas": [
     "Somente professores e coordenadores criam salas. O coordenador edita e arquiva qualquer sala. O professor edita e arquiva apenas as salas de que participa."
    ]
   },
   {
    "cod": "RN002",
    "tit": "Nome",
    "linhas": [
     "O nome é obrigatório, tem no máximo 60 caracteres e não precisa ser único: duas salas podem ter o mesmo nome."
    ]
   },
   {
    "cod": "RN003",
    "tit": "Matéria",
    "linhas": [
     "Toda sala pertence a uma matéria, identificada pelo código (ex.: 00008) e escolhida entre as matérias ativas cadastradas na F10. O professor só cria salas das matérias que leciona de forma ativa (F09), e o coordenador, de qualquer matéria ativa. Se a matéria for arquivada depois, a sala continua ligada a ela e funcionando (F10, RN006). A matéria não pode mais ser alterada depois que a sala tiver monitores alocados ou estiver vinculada a um processo seletivo."
    ]
   },
   {
    "cod": "RN004",
    "tit": "Professores da sala",
    "linhas": [
     "Quem cria a sala entra nela automaticamente como professor. Na criação ou depois, só podem ser adicionados à sala professores que lecionam a matéria dela (F10, RN011). Os professores podem ser removidos depois, mas a sala sempre precisa ter pelo menos um professor."
    ]
   },
   {
    "cod": "RN005",
    "tit": "Máximo de monitores",
    "linhas": [
     "Toda sala começa com zero monitores, e não existe número mínimo: uma sala pode funcionar sem monitores. O professor define o máximo de monitores da sala, um número inteiro igual ou maior que zero, e pode alterá-lo a qualquer momento. Com máximo zero, a sala não recebe monitores. Se o máximo for reduzido para menos que o número atual de monitores, nenhum monitor é removido, mas novas alocações ficam bloqueadas até a sala voltar ao limite. O máximo e a ocupação são visíveis apenas para professores e coordenadores."
    ]
   },
   {
    "cod": "RN006",
    "tit": "Código de convite",
    "linhas": [
     "Ao criar a sala, o sistema gera um código de convite único. O professor pode gerar um código novo, o que invalida o código e o QR Code anteriores."
    ]
   },
   {
    "cod": "RN007",
    "tit": "Entrada por código e QR Code",
    "linhas": [
     "O aluno entra na sala digitando o código de convite ou lendo o QR Code da sala, que leva ao mesmo código. Um código inválido, antigo ou de uma sala arquivada ou excluída é recusado com uma mensagem explicando o motivo."
    ]
   },
   {
    "cod": "RN008",
    "tit": "Convite por e-mail",
    "linhas": [
     "O professor convida alunos cadastrados pelo e-mail, vários de uma vez. O convite fica pendente até o aluno aceitar ou recusar; ele não expira. Não é possível convidar quem já participa da sala nem quem já tem um convite pendente. Se o aluno entrar pelo código, o convite pendente dele é considerado aceito."
    ]
   },
   {
    "cod": "RN009",
    "tit": "Participação única",
    "linhas": [
     "O aluno não pode entrar duas vezes na mesma sala. Se tentar entrar numa sala de que já participa, o sistema avisa."
    ]
   },
   {
    "cod": "RN010",
    "tit": "Saída e remoção",
    "linhas": [
     "O aluno pode sair da sala, e o professor pode removê-lo. Em ambos os casos, o aluno perde o acesso, mas o histórico dele (entregas, presenças, mensagens) é preservado e volta se ele entrar de novo."
    ]
   },
   {
    "cod": "RN011",
    "tit": "Arquivamento",
    "linhas": [
     "O professor pode arquivar e desarquivar a sala a qualquer momento. A sala arquivada vai para a aba Arquivadas e fica somente para leitura: os participantes continuam vendo o conteúdo, mas a sala não aceita novas postagens, mensagens, entradas de alunos, convites nem alocação de monitores, e não aparece para escolha em novos processos seletivos."
    ]
   },
   {
    "cod": "RN012",
    "tit": "Exclusão",
    "linhas": [
     "Somente o coordenador exclui salas. A sala excluída vai para a aba Excluídas recentemente e deixa de aparecer para os participantes. Durante 30 dias, o coordenador pode restaurá-la, e ela volta para a situação anterior (ativa ou arquivada). Depois de 30 dias, a sala é apagada definitivamente."
    ]
   },
   {
    "cod": "RN013",
    "tit": "Sala vinculada a processo seletivo",
    "linhas": [
     "Uma sala não pode ser arquivada nem excluída enquanto estiver vinculada a um processo seletivo com inscrições abertas ou em avaliação."
    ]
   },
   {
    "cod": "RN014",
    "tit": "Busca e filtros",
    "linhas": [
     "As salas podem ser buscadas por nome, matéria ou código da matéria dentro de cada aba. O professor vê as salas de que participa, e o coordenador vê todas."
    ]
   }
  ]
 },
 "F05": {
  "nome": "Gerenciamento de atividades",
  "regras": [
   {
    "cod": "RN001",
    "tit": "Quem publica",
    "linhas": [
     "Somente os professores e os monitores da sala (e o coordenador, em qualquer sala) publicam, editam e excluem atividades. Só é possível publicar, editar e excluir em salas ativas (F04). A sala da atividade não muda depois da publicação."
    ]
   },
   {
    "cod": "RN002",
    "tit": "Pontos obrigatórios",
    "linhas": [
     "Toda atividade tem pelo menos uma questão, e cada questão precisa ter o número de pontos que vale, maior que zero. Sem isso, a atividade não é publicada. A nota do aluno é calculada como pontos obtidos ÷ total de pontos × 10, com duas casas decimais (arredondamento comum)."
    ]
   },
   {
    "cod": "RN003",
    "tit": "Gabarito",
    "linhas": [
     "Questões de múltipla escolha e de caixas de seleção precisam ter pelo menos duas opções e o gabarito marcado; a múltipla escolha tem exatamente uma alternativa correta. Nas caixas de seleção, o aluno só ganha os pontos da questão se marcar exatamente as alternativas corretas. Questões escritas e de PDF não têm opções nem gabarito."
    ]
   },
   {
    "cod": "RN004",
    "tit": "Entrega única",
    "linhas": [
     "Somente alunos ativos da sala entregam a atividade, e cada aluno entrega uma única vez, respondendo todas as questões. Depois de entregue, o aluno não pode alterar as respostas. Na múltipla escolha, o aluno marca exatamente uma opção; nas caixas de seleção, pelo menos uma. Na questão de PDF, o arquivo é um PDF de até 5 MB."
    ]
   },
   {
    "cod": "RN005",
    "tit": "Aceitação de entregas atrasadas",
    "linhas": [
     "Ao criar a atividade, quem a publica escolhe se ela aceita entregas atrasadas. Se não aceitar, nenhuma entrega é recebida depois do prazo (\"O prazo da atividade terminou\"). Se aceitar, a entrega feita depois do prazo é recebida e marcada como \"Atrasada\" para o aluno e para quem gerencia. As regras de atraso ficam visíveis para o aluno antes de ele entregar."
    ]
   },
   {
    "cod": "RN006",
    "tit": "Nota automática",
    "linhas": [
     "A nota só sai automaticamente quando todas as questões da atividade são de marcar. Nesse caso, ela fica disponível para o aluno no momento da entrega."
    ]
   },
   {
    "cod": "RN007",
    "tit": "Correção manual",
    "linhas": [
     "Se a atividade tiver pelo menos uma questão escrita ou de PDF, não existe nota automática. Quem gerencia dá os pontos de cada questão escrita ou de PDF, de zero até o valor da questão, e pode deixar um comentário de correção. As questões de marcar continuam pontuadas pelo gabarito e não recebem pontos à mão. A correção pode ser salva aos poucos; a nota só é liberada para o aluno quando todas as questões da entrega tiverem pontos."
    ]
   },
   {
    "cod": "RN008",
    "tit": "Revisão da correção",
    "linhas": [
     "Quem gerencia pode revisar a correção depois de concluída."
    ]
   },
   {
    "cod": "RN009",
    "tit": "Edição da atividade",
    "linhas": [
     "Depois da primeira entrega, as questões, os pontos e o gabarito não podem mais ser alterados (\"Depois da primeira entrega, as questões, os pontos e o gabarito não mudam\"). O título, as instruções e o prazo continuam editáveis. A mudança de prazo segue a RN018, e as regras de atraso seguem a RN017. A atividade editada mostra a data e a hora da última edição."
    ]
   },
   {
    "cod": "RN010",
    "tit": "Quem não entregou",
    "linhas": [
     "Depois do prazo, quem não entregou fica com a situação \"Não entregue\" e sem nota, o que é diferente de nota zero. Esses alunos não entram na média da turma. Se a atividade aceitar entregas atrasadas e o aluno entregar dentro do prazo final, quando houver, ele passa a ter nota, com a penalidade de atraso aplicada."
    ]
   },
   {
    "cod": "RN011",
    "tit": "Exclusão",
    "linhas": [
     "Uma atividade sem entregas pode ser excluída. Uma atividade com entregas não pode ser excluída, para preservar as notas (\"A atividade já tem entregas e não pode ser excluída\")."
    ]
   },
   {
    "cod": "RN012",
    "tit": "Acompanhamento",
    "linhas": [
     "Quem gerencia vê a lista de alunos da sala com a situação de cada entrega, podendo filtrar por aguardando correção, corrigida, atrasada, pendente e não entregue. Também vê quantos alunos entregaram, a média das entregas corrigidas (pela nota final) e a porcentagem de acerto de cada questão de marcar, sobre as entregas feitas."
    ]
   },
   {
    "cod": "RN013",
    "tit": "Privacidade das notas",
    "linhas": [
     "Cada aluno vê apenas a própria entrega, a própria nota, os pontos de cada questão e o comentário de correção. As notas dos colegas e o gabarito não aparecem para ele."
    ]
   },
   {
    "cod": "RN014",
    "tit": "Exibição no mural",
    "linhas": [
     "A atividade aparece no mural da sala com a etiqueta e a cor do tipo \"Atividade\" (F01), junto com o prazo, o número de questões, o total de pontos, a regra de atraso e, para o aluno, a situação da entrega dele. A atividade não é publicada pela página de nova postagem do mural (F06, RN002): ela vem da aba \"Atividades\"."
    ]
   },
   {
    "cod": "RN015",
    "tit": "Penalidade por atraso",
    "linhas": [
     "Quando a atividade aceita entregas atrasadas, quem a publica escolhe uma única penalidade:",
     "- Nenhuma: a entrega atrasada vale a nota normal.",
     "- Percentual por dia: a nota perde um percentual, um número inteiro de 1 a 100, para cada dia de atraso. Cada período de 24 horas iniciado depois do prazo conta como um dia: entregar 1 hora depois do prazo já conta como 1 dia. A nota final é a nota calculada × (1 − percentual × dias de atraso) e nunca fica abaixo de zero.",
     "- Nota máxima: a entrega atrasada vale no máximo uma nota fixa, de 0 a 10, independentemente de quantos dias de atraso. Se a nota calculada for menor que esse limite, ela continua igual.",
     "A penalidade é aplicada sobre a nota calculada pelos pontos, depois da correção automática ou manual. O aluno e quem gerencia veem a nota antes da penalidade, o desconto aplicado e a nota final."
    ]
   },
   {
    "cod": "RN016",
    "tit": "Prazo final para atrasos",
    "linhas": [
     "Quando a atividade aceita entregas atrasadas, quem a publica pode definir um prazo final, posterior ao prazo normal, que vale com qualquer penalidade. Depois do prazo final, nenhuma entrega é recebida. Sem prazo final, entregas atrasadas são aceitas a qualquer momento."
    ]
   },
   {
    "cod": "RN017",
    "tit": "Alteração das regras de atraso",
    "linhas": [
     "As regras de atraso (aceitar ou não, penalidade, percentual e nota máxima) podem ser alteradas enquanto a atividade não tiver nenhuma entrega atrasada. Depois disso, elas ficam bloqueadas (\"As regras de atraso não mudam depois da primeira entrega atrasada\"), para que todos os atrasados sejam avaliados da mesma forma. O prazo final para atrasos pode ser prorrogado a qualquer momento (ou retirado, o que equivale a aceitar atrasos sem limite), mas não antecipado depois de haver entrega atrasada."
    ]
   },
   {
    "cod": "RN018",
    "tit": "Alteração do prazo",
    "linhas": [
     "Quem gerencia pode mudar o prazo da atividade, antecipando ou prorrogando, antes ou depois de o prazo passar. O novo prazo precisa ser sempre pelo menos 1 hora depois do horário atual (\"O novo prazo precisa ser pelo menos 1 hora depois de agora\"). Se o prazo já tiver passado e for prorrogado, as entregas atrasadas passam a valer como entregas no prazo, sem penalidade, e quem ainda não entregou volta a poder entregar normalmente até o novo prazo: o atraso é sempre calculado pelo prazo atual. Quando houver prazo final para atrasos (RN016), ele precisa continuar depois do novo prazo. Na publicação, o prazo precisa ser depois do horário atual."
    ]
   }
  ]
 },
 "F06": {
  "nome": "Publicação de postagens",
  "regras": [
   {
    "cod": "RN001",
    "tit": "Quem publica",
    "linhas": [
     "Somente coordenadores, professores e monitores publicam postagens. O coordenador publica em qualquer sala, o professor nas salas de que participa e o monitor nas salas em que está alocado. Alunos apenas visualizam. Só é possível publicar em salas ativas (F04): na sala arquivada, o mural fica somente para leitura, e nada é publicado, editado, fixado ou excluído."
    ]
   },
   {
    "cod": "RN002",
    "tit": "Tipo da postagem",
    "linhas": [
     "Toda postagem tem exatamente um tipo, escolhido entre os tipos ativos (F01). O tipo define os campos exigidos, a etiqueta e a cor da postagem. Os tipos personalizados seguem os campos do Extra. Atividade, Chamada e Avaliação não são publicadas pelo mural."
    ]
   },
   {
    "cod": "RN003",
    "tit": "Campos obrigatórios",
    "linhas": [
     "A postagem só é publicada quando todos os campos obrigatórios do seu tipo estão preenchidos. O título tem no máximo 120 caracteres, e o texto, no máximo 5.000. Se faltar algum campo, o sistema informa quais. Campos que não pertencem ao tipo não são aceitos."
    ]
   },
   {
    "cod": "RN004",
    "tit": "Aula",
    "linhas": [
     "A aula exige data, horário de início e um link externo (RN009). A data e o horário não podem estar no passado; na edição, isso só é conferido se a data ou o horário mudar. A aula acontece fora do sistema: só o link é guardado, e o chat ou a gravação do serviço externo não são trazidos para a aplicação. A chamada ligada à aula é aberta pela F11, que guarda a aula a que pertence."
    ]
   },
   {
    "cod": "RN005",
    "tit": "Atividade",
    "linhas": [
     "A atividade segue as regras da F05. Ela é publicada no mural com o prazo, o número de questões, o total de pontos e a regra de atraso visíveis para os alunos. Ela não é publicada pela página de nova postagem do mural: vem da aba \"Atividades\" da sala (F05, RN014)."
    ]
   },
   {
    "cod": "RN006",
    "tit": "Comunicado",
    "linhas": [
     "O comunicado é um aviso para a sala toda: todos os participantes da sala veem. Ele pode ser fixado no topo do mural (RN010)."
    ]
   },
   {
    "cod": "RN007",
    "tit": "Material didático",
    "linhas": [
     "O material didático exige a unidade ou o assunto, com até 120 caracteres, e pelo menos um arquivo ou um link. O arquivo pode ser de qualquer formato, com até 10 MB."
    ]
   },
   {
    "cod": "RN008",
    "tit": "Extra e tipos personalizados",
    "linhas": [
     "O Extra e os tipos personalizados exigem texto. O link e o anexo são opcionais, e o anexo pode ser de qualquer formato, com até 10 MB."
    ]
   },
   {
    "cod": "RN009",
    "tit": "Links",
    "linhas": [
     "Todo link informado numa postagem precisa começar com http:// ou https:// e ter até 500 caracteres."
    ]
   },
   {
    "cod": "RN010",
    "tit": "Fixar no topo",
    "linhas": [
     "Somente comunicados podem ser fixados no topo do mural, na publicação ou depois. O autor, os professores da sala e o coordenador fixam e desafixam o comunicado. Os comunicados fixados aparecem antes das demais postagens."
    ]
   },
   {
    "cod": "RN011",
    "tit": "Edição",
    "linhas": [
     "Somente o autor edita a própria postagem. O tipo, a sala e o autor da postagem não podem ser alterados, e a edição segue as mesmas validações da publicação. Uma postagem editada mostra a data e a hora da última edição. Fixar e desafixar não são edição: usam a ação própria (RN010). A edição de atividades segue também a RN009 da F05."
    ]
   },
   {
    "cod": "RN012",
    "tit": "Exclusão",
    "linhas": [
     "O autor exclui as próprias postagens. Professores da sala e coordenadores excluem qualquer postagem da sala. A exclusão de atividades segue também a RN011 da F05: uma atividade com entregas não pode ser excluída."
    ]
   },
   {
    "cod": "RN013",
    "tit": "Visualização do mural",
    "linhas": [
     "Somente os participantes ativos da sala e o coordenador veem o mural. As postagens aparecem da mais recente para a mais antiga, com os comunicados fixados primeiro. O mural pode ser filtrado por tipo de postagem. A postagem de um tipo excluído (F01, RN006) continua no mural com o último nome e a última cor do tipo e a indicação \"tipo excluído\"."
    ]
   },
   {
    "cod": "RN014",
    "tit": "Chamada",
    "linhas": [
     "A chamada segue as regras da F11. Ela não é publicada pela página de nova postagem do mural: é aberta pela página de presença da sala e aparece no mural, com o título, a data e a situação. Na chamada pelo link, o cartão mostra aos alunos o botão \"Estou presente\" enquanto ela está aberta. Na chamada manual, o botão não aparece, e só a equipe da sala marca presença (F11, RN014). Uma chamada não é excluída pelo mural: quando aberta por engano, ela é cancelada (F11, RN008)."
    ]
   },
   {
    "cod": "RN015",
    "tit": "Avaliação",
    "linhas": [
     "A avaliação segue as regras da F13. Ela não é publicada pela página de nova postagem do mural: só o professor da sala a posta, pela página de avaliações da sala, uma única vez por sala (F13, RN004). No mural, ela mostra o título, o prazo e a situação e, enquanto está aberta, mostra aos alunos o botão \"Avaliar monitor\" (F13, RN005). As respostas não aparecem no mural."
    ]
   }
  ]
 },
 "F07": {
  "nome": "Canal de comunicação",
  "regras": [
   {
    "cod": "RN001",
    "tit": "Lista de participantes",
    "linhas": [
     "A página \"Nova conversa\" mostra, para cada sala ativa de que a pessoa participa, os avatares dos participantes ativos, separados em professores, monitores e alunos. Clicar num avatar abre a conversa individual com aquela pessoa."
    ]
   },
   {
    "cod": "RN002",
    "tit": "Conversa individual",
    "linhas": [
     "Existe uma única conversa individual para cada par de pessoas, mesmo que elas participem de várias salas em comum. Qualquer participante pode iniciar conversa com qualquer outro, inclusive aluno com aluno, desde que os dois participem de pelo menos uma mesma sala ativa. Ninguém conversa individualmente consigo mesmo."
    ]
   },
   {
    "cod": "RN003",
    "tit": "Comentários da postagem",
    "linhas": [
     "Toda postagem tem a sua conversa de comentários, ligada à sala e à postagem, que aparece no rodapé do cartão no mural. Só comenta e lê os comentários quem pode ver a postagem."
    ]
   },
   {
    "cod": "RN004",
    "tit": "Chat geral da sala",
    "linhas": [
     "Toda sala tem um único chat geral, de que participam todos os participantes ativos (professores, monitores e alunos). O coordenador, mesmo sem participar da sala, lê o chat para moderá-lo, mas não escreve nele."
    ]
   },
   {
    "cod": "RN005",
    "tit": "Conteúdo da mensagem",
    "linhas": [
     "A mensagem precisa ter texto, anexo ou os dois. O texto tem até 2.000 caracteres, e os espaços no começo e no fim são ignorados. O anexo é um único arquivo, de qualquer formato, com até 10 MB. Quem pode ler a conversa pode baixar o anexo, e imagens e PDFs têm prévia."
    ]
   },
   {
    "cod": "RN006",
    "tit": "Responder mensagem",
    "linhas": [
     "Qualquer mensagem pode responder outra mensagem da mesma conversa. A resposta mostra o autor e um trecho da original, e clicar no trecho leva até ela."
    ]
   },
   {
    "cod": "RN007",
    "tit": "Edição",
    "linhas": [
     "Só o autor edita a própria mensagem visível, podendo alterar o texto e trocar ou remover o anexo, desde que a mensagem continue com texto ou anexo. A mensagem passa a mostrar \"editada\", e as leituras são zeradas: quem já tinha lido precisa ler de novo."
    ]
   },
   {
    "cod": "RN008",
    "tit": "Exclusão",
    "linhas": [
     "Só o autor exclui a própria mensagem visível. O texto e o anexo são apagados e no lugar dela aparece \"Mensagem apagada\", para que as respostas a ela continuem fazendo sentido."
    ]
   },
   {
    "cod": "RN009",
    "tit": "Confirmação de leitura",
    "linhas": [
     "Na conversa individual, o remetente vê \"Lida\" quando a outra pessoa abre a conversa. Nos comentários e no chat da sala, o remetente vê quantas pessoas leram e quem são. Abrir a conversa marca como lidas todas as mensagens dos outros; a pessoa também pode marcar a conversa como lida pela lista de Mensagens."
    ]
   },
   {
    "cod": "RN010",
    "tit": "Mensagens não lidas",
    "linhas": [
     "Cada conversa da lista de Mensagens mostra quantas mensagens visíveis dos outros ainda não foram lidas pela pessoa."
    ]
   },
   {
    "cod": "RN011",
    "tit": "Moderação",
    "linhas": [
     "Professores e coordenadores podem ocultar mensagens visíveis dos comentários e do chat da sala. O professor modera as salas de que é professor, e o coordenador, todas. No lugar delas aparece \"Mensagem ocultada pela moderação\". Conversas individuais não são moderadas."
    ]
   },
   {
    "cod": "RN012",
    "tit": "Sala arquivada ou excluída",
    "linhas": [
     "Numa sala arquivada (F04), os comentários e o chat da sala ficam somente para leitura. Numa sala excluída, eles ficam inacessíveis até a sala ser restaurada. Conversas individuais continuam funcionando se as duas pessoas ainda tiverem outra sala ativa em comum. Se não tiverem, ficam somente para leitura."
    ]
   },
   {
    "cod": "RN013",
    "tit": "Saída da sala",
    "linhas": [
     "Quem sai ou é removido da sala perde o acesso aos comentários e ao chat dela. As mensagens que a pessoa enviou continuam no histórico."
    ]
   },
   {
    "cod": "RN014",
    "tit": "Ordem das mensagens",
    "linhas": [
     "As mensagens aparecem em ordem cronológica, da mais antiga para a mais nova, e a conversa abre na primeira mensagem não lida."
    ]
   }
  ]
 },
 "F08": {
  "nome": "Certificados de monitoria",
  "regras": [
   {
    "cod": "RN001",
    "tit": "Assinatura",
    "linhas": [
     "Existe uma única assinatura no sistema, cadastrada pela coordenação, com nome e imagem opcional em PNG ou JPG de até 500 KB. O cargo é sempre \"Coordenador\" e não é digitado. A coordenação vê uma prévia de como a assinatura aparece no certificado. Sem imagem, o certificado mostra o nome escrito."
    ]
   },
   {
    "cod": "RN002",
    "tit": "Alteração e exclusão da assinatura",
    "linhas": [
     "A coordenação pode alterar a assinatura, remover só a imagem ou excluí-la. Sem assinatura, nenhum certificado pode ser aprovado nem reemitido. Os certificados emitidos guardam uma cópia da assinatura usada e não mudam quando ela é alterada ou excluída."
    ]
   },
   {
    "cod": "RN003",
    "tit": "Configuração de horas",
    "linhas": [
     "Só a coordenação define as horas por monitoria e o número de monitorias que rendem horas, ambos inteiros maiores que zero, e pode alterá-los a qualquer momento. Ninguém digita horas num certificado. A configuração nasce com 10 horas e limite 2."
    ]
   },
   {
    "cod": "RN004",
    "tit": "Horas do certificado",
    "linhas": [
     "O certificado vale as horas por monitoria que estavam na configuração quando o aluno se inscreveu no processo seletivo (F03). Alterar a configuração depois não muda as horas de quem já se inscreveu. Quem cancela e se inscreve de novo fica com as horas da nova inscrição."
    ]
   },
   {
    "cod": "RN005",
    "tit": "Limite de monitorias com horas",
    "linhas": [
     "O limite vale para todo o curso do aluno. As horas vão para as primeiras monitorias, pela ordem de aprovação, até o limite. As monitorias além do limite também recebem certificado, com a indicação \"Sem horas complementares: limite de monitorias atingido\". Ocupam vaga os certificados disponíveis com horas."
    ]
   },
   {
    "cod": "RN006",
    "tit": "Geração automática",
    "linhas": [
     "No último dia do semestre (31 de julho ou 31 de dezembro), o sistema gera um certificado \"Aguardando aval\" para cada aluno aprovado num processo seletivo (F02) daquele semestre, com a matéria e as salas em que foi alocado. Aprovações em mais de um processo da mesma matéria e semestre viram um único certificado, com todas as salas e as horas da primeira inscrição. Para a apresentação do sistema, a coordenação pode adiantar a geração do semestre atual pelo botão \"Gerar certificados agora\"; quem já tem certificado da matéria no semestre não ganha outro."
    ]
   },
   {
    "cod": "RN007",
    "tit": "Quem dá o aval",
    "linhas": [
     "Só a coordenação aprova ou recusa os certificados. O professor apenas acompanha os das matérias que leciona (F10). Antes de decidir, a coordenação vê quantas horas o certificado vai receber e quantas monitorias com horas o aluno já usou."
    ]
   },
   {
    "cod": "RN008",
    "tit": "Aprovação",
    "linhas": [
     "Só o certificado \"Aguardando aval\" é aprovado. Ele passa para \"Disponível\" e recebe o código público (AN-ano-número), a data de emissão, as horas (RN004 e RN005), a cópia da assinatura atual e quem aprovou. A observação é opcional."
    ]
   },
   {
    "cod": "RN009",
    "tit": "Recusa e reabertura",
    "linhas": [
     "Só o certificado \"Aguardando aval\" é recusado, e a justificativa é obrigatória. O monitor vê a justificativa. Só a coordenação reabre um certificado recusado, que volta para \"Aguardando aval\"."
    ]
   },
   {
    "cod": "RN010",
    "tit": "Um certificado ativo por vez",
    "linhas": [
     "Existe no máximo um certificado \"Aguardando aval\" ou \"Disponível\" por monitor, matéria e semestre."
    ]
   },
   {
    "cod": "RN011",
    "tit": "Reemissão",
    "linhas": [
     "A coordenação reemite um certificado disponível. A versão atual é cancelada e uma nova versão é emitida com novo código e a assinatura atual. A reemissão continua na mesma vaga do limite e com as mesmas horas da versão anterior."
    ]
   },
   {
    "cod": "RN012",
    "tit": "Cancelamento",
    "linhas": [
     "A coordenação cancela um certificado disponível sem reemitir. A versão cancelada continua no histórico, o download fica bloqueado e a vaga no limite de monitorias com horas é liberada."
    ]
   },
   {
    "cod": "RN013",
    "tit": "Visão do monitor",
    "linhas": [
     "O monitor vê só os próprios certificados, com a situação de cada um. \"Aguardando aval\" aparece como em análise, sem download. \"Disponível\" pode ser visualizado e baixado em PDF. \"Recusado\" mostra a justificativa. O monitor também vê quantas monitorias com horas já usou (\"1 de 2\") e o total de horas obtidas. O aluno que não é monitor nem tem certificados não vê a página."
    ]
   },
   {
    "cod": "RN014",
    "tit": "PDF do certificado",
    "linhas": [
     "O certificado é um PDF de uma página em paisagem, com o nome do monitor, a matéria, o semestre, as salas, as horas (ou a indicação de que não há horas), a data de emissão, a versão, a assinatura e o código público."
    ]
   },
   {
    "cod": "RN015",
    "tit": "Verificação pública",
    "linhas": [
     "Qualquer pessoa, sem login, digita o código e vê se o certificado é válido, cancelado ou inexistente. Para o válido, aparecem o monitor, a matéria, o semestre, as horas e a data de emissão."
    ]
   },
   {
    "cod": "RN016",
    "tit": "Histórico",
    "linhas": [
     "Cada certificado guarda o histórico de geração, aprovação, recusa, reabertura, reemissão e cancelamento, com data e responsável. O histórico é visível para o professor da matéria e para a coordenação."
    ]
   },
   {
    "cod": "RN017",
    "tit": "Notificações",
    "linhas": [
     "O monitor é avisado por e-mail quando o certificado é aprovado, recusado, reemitido ou cancelado."
    ]
   }
  ]
 },
 "F09": {
  "nome": "Gerenciamento de usuários",
  "regras": [
   {
    "cod": "RN001",
    "tit": "Acesso só por usuário adicionado",
    "linhas": [
     "Só tem acesso à plataforma quem foi adicionado pela coordenação, criou a senha pelo convite e não foi removido."
    ]
   },
   {
    "cod": "RN002",
    "tit": "Adicionar usuário",
    "linhas": [
     "Somente o coordenador adiciona usuários, um por vez, num formulário com o e-mail, o papel, o nome completo e, se for aluno, a matrícula. Ao adicionar um professor, o coordenador pode informar as matérias ativas que ele leciona, mas isso não é obrigatório: o professor pode ficar sem matéria até ser alocado numa matéria (RN011 e F10, RN011). O e-mail precisa ser válido e não pode já estar cadastrado. O papel definido ao adicionar é permanente: nenhum usuário tem o papel alterado depois."
    ]
   },
   {
    "cod": "RN003",
    "tit": "Convite",
    "linhas": [
     "Ao adicionar um usuário, o sistema envia por e-mail um convite com o link de primeiro acesso. O link não expira: vale até a pessoa criar a senha. Enquanto o convite estiver pendente, o coordenador pode reenviá-lo, o que gera um novo link e invalida o anterior, ou cancelá-lo, o que retira o usuário da lista."
    ]
   },
   {
    "cod": "RN004",
    "tit": "Primeiro acesso",
    "linhas": [
     "Pelo link do convite, a pessoa só cria a senha, com no mínimo 8 caracteres. O nome e a matrícula já foram informados pelo coordenador. Depois disso, o usuário fica ativo."
    ]
   },
   {
    "cod": "RN005",
    "tit": "Matrícula do aluno",
    "linhas": [
     "A matrícula é obrigatória para aluno, só tem números, é única no sistema e é usada para conferir o histórico acadêmico (F03, RN003)."
    ]
   },
   {
    "cod": "RN006",
    "tit": "Remover usuário",
    "linhas": [
     "O coordenador remove o acesso de um usuário, com confirmação. A pessoa não consegue mais entrar e sai de todas as salas. Todo o histórico dela é mantido: mensagens, entregas, notas, inscrições, certificados, postagens e atividades continuam no sistema com o nome dela. Se o mesmo e-mail for adicionado de novo, a pessoa recupera esse histórico e recebe um novo convite. Um professor que é o único professor de alguma matéria não pode ser removido até outro professor ser alocado nela (F10, RN011)."
    ]
   },
   {
    "cod": "RN007",
    "tit": "Sempre um coordenador",
    "linhas": [
     "O sistema precisa ter sempre pelo menos um coordenador ativo. O último coordenador ativo não pode ser removido. Nenhum coordenador remove a si mesmo."
    ]
   },
   {
    "cod": "RN008",
    "tit": "Usuários iniciais",
    "linhas": [
     "Ao criar o site, o sistema cadastra três usuários iniciais, já ativos e com a senha \"senha\": o coordenador coord@email.com, o professor prof@email.com, que leciona todas as matérias iniciais (F10), e o aluno aluno@email.com, com a matrícula 2024300050. A partir deles, os demais usuários são cadastrados pela tela."
    ]
   },
   {
    "cod": "RN009",
    "tit": "Busca e filtros",
    "linhas": [
     "A lista de usuários pode ser buscada por nome, e-mail ou matrícula e filtrada por papel e por situação."
    ]
   },
   {
    "cod": "RN010",
    "tit": "Histórico de alterações",
    "linhas": [
     "Cada usuário tem um histórico de alterações: adição, primeiro acesso, mudanças de matérias, remoção e nova adição, com a data e o responsável."
    ]
   },
   {
    "cod": "RN011",
    "tit": "Matérias do professor",
    "linhas": [
     "O coordenador gerencia as matérias que cada professor leciona, adicionando ou retirando matérias a qualquer momento. Só podem ser adicionadas matérias ativas. A retirada segue as regras da F10: a matéria precisa continuar com pelo menos um professor (F10, RN011), e o professor não pode estar em nenhuma sala ativa dessa matéria (F10, RN012). Um professor sem matéria não cria salas nem processos seletivos."
    ]
   }
  ]
 },
 "F10": {
  "nome": "Gerenciamento de matérias",
  "regras": [
   {
    "cod": "RN001",
    "tit": "Permissão",
    "linhas": [
     "Somente o coordenador cadastra, edita, arquiva, desarquiva e exclui matérias. Professores e alunos apenas veem as matérias."
    ]
   },
   {
    "cod": "RN002",
    "tit": "Código",
    "linhas": [
     "O código é obrigatório, tem só números e segue o formato do histórico acadêmico (ex.: 00008). Ele é único, contando também as matérias arquivadas. É o código que liga a matéria às disciplinas aprovadas do histórico (F03, RN008)."
    ]
   },
   {
    "cod": "RN003",
    "tit": "Nome",
    "linhas": [
     "O nome é obrigatório e tem no máximo 120 caracteres."
    ]
   },
   {
    "cod": "RN004",
    "tit": "Edição",
    "linhas": [
     "O nome e a descrição podem ser alterados a qualquer momento. O código só pode ser alterado enquanto a matéria não estiver em uso por nenhuma sala nem processo seletivo. Os professores da matéria seguem a RN011 e a RN012."
    ]
   },
   {
    "cod": "RN005",
    "tit": "Arquivamento",
    "linhas": [
     "O coordenador pode arquivar uma matéria. A matéria arquivada vai para a aba Arquivadas e não pode ser escolhida na criação de novas salas (F04) nem de novos processos seletivos (F02)."
    ]
   },
   {
    "cod": "RN006",
    "tit": "Salas existentes",
    "linhas": [
     "Arquivar uma matéria não arquiva nem altera as salas que já a usam. Elas continuam ligadas à matéria e funcionando normalmente."
    ]
   },
   {
    "cod": "RN007",
    "tit": "Desarquivamento",
    "linhas": [
     "O coordenador pode desarquivar a matéria a qualquer momento. Ela volta a poder ser usada em novas salas e processos seletivos e volta a ficar ativa para os professores que a lecionavam."
    ]
   },
   {
    "cod": "RN008",
    "tit": "Matérias do professor",
    "linhas": [
     "Na conta do professor aparecem as salas ativas de que ele participa, com a matéria de cada uma, e as matérias que ele leciona de forma ativa. Quando uma matéria é arquivada, ela deixa de estar ativa para o professor: ele não pode criar salas nem processos seletivos com ela, e ela não pode ser atribuída a professores (F09, RN002 e RN011). A matéria continua ligada às salas que já existem."
    ]
   },
   {
    "cod": "RN009",
    "tit": "Exclusão",
    "linhas": [
     "Uma matéria que nunca foi usada, ou seja, sem salas e sem processos seletivos, pode ser excluída. As demais só podem ser arquivadas."
    ]
   },
   {
    "cod": "RN010",
    "tit": "Busca e filtros",
    "linhas": [
     "As matérias podem ser buscadas por código ou nome dentro de cada aba."
    ]
   },
   {
    "cod": "RN011",
    "tit": "Professores da matéria",
    "linhas": [
     "Ao criar ou editar uma matéria, o coordenador escolhe os professores que a lecionam, entre os professores que não foram removidos (F09). Toda matéria precisa ter sempre pelo menos um professor: ela não é salva sem professor, e o último professor de uma matéria não pode ser retirado dela. Essa escolha é a mesma das matérias que o professor leciona (F09, RN011): o que muda num lugar muda no outro."
    ]
   },
   {
    "cod": "RN012",
    "tit": "Retirada de professor",
    "linhas": [
     "Um professor só pode ser retirado de uma matéria se não estiver em nenhuma sala ativa dessa matéria. Se estiver, ele precisa ser removido dessas salas primeiro (F04, RN004). O sistema informa quais salas impedem a retirada."
    ]
   }
  ]
 },
 "F11": {
  "nome": "Registro de presença",
  "regras": [
   {
    "cod": "RN001",
    "tit": "Quem abre a chamada",
    "linhas": [
     "O monitor alocado na sala, o professor da sala e o coordenador podem abrir, encerrar, cancelar e editar chamadas. Só é possível abrir chamadas em salas ativas (F04). Toda chamada é ligada a uma única sala, definida quando ela é aberta, e não pode ser trocada de sala depois: a aula ligada (RN003), os alunos que marcam presença (RN005) e o mural em que ela aparece (RN013) são sempre dessa sala. Na edição, só o título muda."
    ]
   },
   {
    "cod": "RN002",
    "tit": "Uma chamada por dia",
    "linhas": [
     "Cada sala pode ter no máximo uma chamada por dia. Uma chamada cancelada não conta, e outra pode ser aberta no mesmo dia."
    ]
   },
   {
    "cod": "RN003",
    "tit": "Link de presença",
    "linhas": [
     "Cada chamada pelo link tem um link único, gerado ao abrir a chamada. A chamada manual não tem link (RN014). A chamada pode ser ligada a uma aula da sala, mostrando o botão \"Marcar presença\" no cartão da aula, ou ser avulsa, apenas com o link para copiar e enviar."
    ]
   },
   {
    "cod": "RN004",
    "tit": "Presença ligada à conta",
    "linhas": [
     "Ao abrir o link, a pessoa precisa estar logada. Se não estiver, ela faz o login e volta para a página da chamada. A página mostra a sala, o título e a data, e o botão \"Estou presente\". A presença registrada é sempre a da própria conta: ninguém marca presença por outra pessoa pelo link."
    ]
   },
   {
    "cod": "RN005",
    "tit": "Quem marca presença pelo link",
    "linhas": [
     "Somente alunos ativos da sala marcam presença pelo link. Quem não participa da sala vê a mensagem \"Você não faz parte desta sala\". Cada aluno marca presença uma única vez por chamada, e o sistema guarda a data e a hora."
    ]
   },
   {
    "cod": "RN006",
    "tit": "Encerramento",
    "linhas": [
     "Ao abrir a chamada, escolhe-se entre encerrar quando quiser, em que alguém encerra a chamada, e tempo limite, de 1 a 24 horas. Em qualquer caso, a chamada nunca fica aberta por mais de 24 horas: se ninguém encerrar, ela fecha sozinha. Depois de encerrada, a chamada não aceita mais presenças pelo link, e quem não tem presença registrada fica como ausente."
    ]
   },
   {
    "cod": "RN007",
    "tit": "Presença manual",
    "linhas": [
     "O monitor, o professor ou o coordenador pode marcar ou retirar a presença de qualquer aluno da sala, com a chamada aberta ou encerrada. A presença manual fica identificada como manual, com quem a registrou e quando."
    ]
   },
   {
    "cod": "RN008",
    "tit": "Cancelamento",
    "linhas": [
     "Uma chamada aberta por engano pode ser cancelada, esteja ela aberta ou encerrada. Ela deixa de aceitar presenças, não aparece no painel e não conta no percentual de ninguém. A chamada cancelada não volta a ser aberta."
    ]
   },
   {
    "cod": "RN009",
    "tit": "Painel do aluno",
    "linhas": [
     "Cada aluno vê, para cada sala, o percentual de presença, calculado como presenças ÷ chamadas encerradas × 100, e a lista de chamadas com data, título e se esteve presente ou ausente. Sem chamadas encerradas, o percentual não é mostrado."
    ]
   },
   {
    "cod": "RN010",
    "tit": "Aluno que entrou depois",
    "linhas": [
     "Só contam para o aluno as chamadas de dias a partir da data em que ele entrou na sala (F04). Chamadas anteriores não aparecem como ausência. Para isso, cada chamada guarda os alunos da sala no momento em que é aberta; o aluno que entra na sala no mesmo dia, depois da abertura, passa a fazer parte da chamada quando a presença dele é registrada."
    ]
   },
   {
    "cod": "RN011",
    "tit": "Visão do monitor e do professor",
    "linhas": [
     "O monitor e o professor veem cada chamada com a lista de presentes e ausentes e um resumo com o percentual de presença de cada aluno na sala. Não existe frequência mínima nem alerta por percentual baixo."
    ]
   },
   {
    "cod": "RN012",
    "tit": "Sala arquivada e aluno que saiu",
    "linhas": [
     "Numa sala arquivada (F04), nenhuma chamada nova pode ser aberta, e as chamadas abertas são encerradas automaticamente. O aluno que saiu da sala continua vendo, no painel, o histórico de presença dela."
    ]
   },
   {
    "cod": "RN013",
    "tit": "Exibição no mural",
    "linhas": [
     "A chamada é um tipo de postagem do sistema (F01). Ao ser aberta, ela é publicada no mural da sala com a etiqueta e a cor do tipo \"Chamada\", o título, a data e a situação. Enquanto uma chamada pelo link está aberta, o cartão mostra aos alunos o botão \"Estou presente\". Na chamada manual, o botão não aparece (RN014). Depois de encerrada ou cancelada, ela continua no mural com a situação atualizada."
    ]
   },
   {
    "cod": "RN014",
    "tit": "Chamada manual",
    "linhas": [
     "Ao abrir a chamada, escolhe-se a forma de registro: pelo link ou manual. Na chamada manual, nenhum link é gerado e o aluno não marca a própria presença: o botão \"Estou presente\" não aparece no mural nem no cartão da aula. Só o monitor, o professor ou o coordenador marca a presença de cada aluno (RN007). Ao encerrar, quem não foi marcado fica ausente. A forma de registro não pode ser trocada depois que a chamada é aberta."
    ]
   }
  ]
 },
 "F12": {
  "nome": "Relatório de monitoria",
  "regras": [
   {
    "cod": "RN001",
    "tit": "Autoria",
    "linhas": [
     "Só o monitor da sala escreve relatórios, e só nas salas em que é monitor. Os monitores de cada sala são os que a F04 guarda, alocados pelo processo seletivo (F02). Cada relatório pertence a uma única sala, escolhida ao criá-lo, e a sala não pode ser trocada depois. O autor é sempre quem cria o relatório."
    ]
   },
   {
    "cod": "RN002",
    "tit": "Quem lê",
    "linhas": [
     "Um relatório enviado pode ser lido pelo monitor que o escreveu, pelos professores da sala e pelo coordenador. O professor vê apenas os relatórios das salas em que leciona. O coordenador vê os relatórios de todas as salas e pode filtrar por sala e por monitor. Alunos, outros monitores e professores de outras salas não veem os relatórios, e o aluno que não é monitor não tem esta tela no menu."
    ]
   },
   {
    "cod": "RN003",
    "tit": "Campos",
    "linhas": [
     "O título é obrigatório e tem no máximo 100 caracteres. O texto é obrigatório e tem no máximo 5.000 caracteres. Os anexos são opcionais, com até 3 arquivos PDF ou imagem de até 10 MB cada."
    ]
   },
   {
    "cod": "RN004",
    "tit": "Período coberto",
    "linhas": [
     "O relatório informa o período que ele cobre, com data de início e de fim. A data de início não pode ser depois da data de fim, e a data de fim não pode estar no futuro. Os períodos de relatórios diferentes podem se sobrepor."
    ]
   },
   {
    "cod": "RN005",
    "tit": "Vários relatórios",
    "linhas": [
     "O monitor pode escrever quantos relatórios quiser para a mesma sala, por exemplo um por mês ou um no fim do semestre."
    ]
   },
   {
    "cod": "RN006",
    "tit": "Rascunho",
    "linhas": [
     "O relatório é salvo primeiro como rascunho. Enquanto é rascunho, só o autor o vê e pode editá-lo, enviá-lo ou excluí-lo. Um rascunho excluído some sem deixar registro."
    ]
   },
   {
    "cod": "RN007",
    "tit": "Envio",
    "linhas": [
     "Ao enviar, o relatório passa a ser visto pelos professores da sala e pelo coordenador (RN002), e o sistema guarda a data e a hora do envio. Um relatório enviado não pode mais ser editado nem enviado de novo."
    ]
   },
   {
    "cod": "RN008",
    "tit": "Exclusão depois do envio",
    "linhas": [
     "O monitor que enviou o relatório pode excluí-lo depois do envio, com confirmação. O relatório não some da lista, mas passa para a situação Excluído e aparece apenas como \"Relatório excluído pelo monitor em [data]\": o título, a sala, o período, o texto e os anexos deixam de ser exibidos para todos. A exclusão não pode ser desfeita. Só o autor exclui o próprio relatório: o professor e o coordenador apenas leem."
    ]
   },
   {
    "cod": "RN009",
    "tit": "Fim da monitoria",
    "linhas": [
     "Se a sala for arquivada ou excluída (F04), ou se o monitor deixar de ser monitor dela, os relatórios já enviados continuam disponíveis para leitura, mas o monitor não pode criar novos relatórios nem enviar rascunhos daquela sala."
    ]
   }
  ]
 },
 "F13": {
  "nome": "Avaliação",
  "regras": [
   {
    "cod": "RN001",
    "tit": "Dois tipos de avaliação",
    "linhas": [
     "A avaliação avulsa e a avaliação postada pelo professor são distintas. A avulsa fica na área \"Fazer uma avaliação\" da sala e pode ser enviada a qualquer momento. A postada aparece no mural da sala, só existe quando o professor a posta e só recebe respostas dos alunos. Responder à avaliação postada não conta no limite da avaliação avulsa (RN003). Só alunos avaliam: monitores, professores e coordenadores não enviam avaliações."
    ]
   },
   {
    "cod": "RN002",
    "tit": "Avaliação avulsa do monitor",
    "linhas": [
     "O aluno ativo da sala pode avaliar um monitor da sala pela área \"Fazer uma avaliação\". Se a sala tiver mais de um monitor, o aluno escolhe qual avaliar. A avaliação é só texto, com até 1.000 caracteres, e não tem nota."
    ]
   },
   {
    "cod": "RN003",
    "tit": "Uma avaliação avulsa por mês",
    "linhas": [
     "Cada aluno pode enviar no máximo uma avaliação avulsa por mês em cada sala. O limite é por aluno: dois alunos da mesma sala podem enviar uma avaliação cada um no mesmo mês. Editar ou excluir a avaliação não libera uma nova no mesmo mês. Se o aluno já enviou uma avaliação avulsa naquela sala no mês, o sistema informa a partir de que dia ele pode enviar outra (o primeiro dia do mês seguinte)."
    ]
   },
   {
    "cod": "RN004",
    "tit": "Avaliação postada pelo professor",
    "linhas": [
     "\"Avaliação\" é um tipo de postagem do sistema (F01). Só um professor da sala posta a avaliação, pela página de avaliações da sala: coordenadores, monitores e alunos não podem postá-la. O professor não é obrigado a postar, mas, se postar, só pode fazê-lo uma única vez por sala, com um prazo a partir de hoje. Como cada sala corresponde a um período, isso dá no máximo uma avaliação postada por período. Depois de postada, a opção de postar outra avaliação deixa de aparecer naquela sala."
    ]
   },
   {
    "cod": "RN005",
    "tit": "Exibição no mural",
    "linhas": [
     "A avaliação postada aparece no mural da sala com a etiqueta e a cor do tipo \"Avaliação\", o título, o prazo e a situação. Ela fica \"Aberta\" até o fim do dia do prazo. Enquanto está aberta, os alunos ativos da sala veem o botão \"Avaliar monitor\". Depois que o aluno responde, o cartão mostra que a resposta dele foi enviada. Quando o prazo termina, a avaliação fica \"Encerrada\" e não recebe mais respostas. As respostas não aparecem no mural."
    ]
   },
   {
    "cod": "RN006",
    "tit": "Resposta à avaliação postada",
    "linhas": [
     "Para responder, o aluno dá, sobre cada monitor da sala, uma nota de 1 a 5 estrelas e um texto com até 1.000 caracteres, e os dois são obrigatórios. Cada aluno responde uma única vez sobre cada monitor, e quem excluiu a própria resposta não pode responder de novo. Responder não é obrigatório: a avaliação fica disponível no mural para o aluno responder até o prazo."
    ]
   },
   {
    "cod": "RN007",
    "tit": "Acompanhamento da avaliação postada",
    "linhas": [
     "O professor da sala e o coordenador veem quantos alunos ativos já responderam, a média das estrelas de cada monitor e os textos das respostas, sem o nome de quem respondeu. Respostas excluídas não contam no número de respostas nem na média; respostas editadas entram com a nota e o texto novos."
    ]
   },
   {
    "cod": "RN008",
    "tit": "Anonimato",
    "linhas": [
     "Todas as avaliações são anônimas, tanto as avulsas quanto as respostas à avaliação postada. Quem lê vê apenas \"Aluno anônimo\", a sala, o monitor avaliado e a data. O sistema guarda quem enviou só para aplicar o limite por mês (RN003), impedir que um aluno responda duas vezes (RN006) e permitir que o próprio aluno edite, exclua e veja as suas avaliações (RN010 e RN011), e não mostra essa informação a ninguém."
    ]
   },
   {
    "cod": "RN009",
    "tit": "Quem lê",
    "linhas": [
     "As avaliações são lidas pelos professores da sala e pelo coordenador. O monitor avaliado não vê as avaliações sobre si, e os alunos não veem as avaliações dos outros alunos."
    ]
   },
   {
    "cod": "RN010",
    "tit": "Edição e exclusão pelo aluno",
    "linhas": [
     "O aluno pode editar ou excluir as próprias avaliações: a avulsa a qualquer momento e a resposta à avaliação postada enquanto ela estiver aberta. A exclusão pede confirmação e não pode ser desfeita. Uma avaliação editada aparece para quem lê com o texto novo (e, na resposta, a nota nova) e a marca \"Avaliação editada em [data]\". Uma avaliação excluída continua na lista de quem lê apenas como \"Avaliação excluída pelo aluno em [data]\", sem texto nem nota."
    ]
   },
   {
    "cod": "RN011",
    "tit": "Ver avaliações anônimas",
    "linhas": [
     "O aluno tem a aba \"Ver avaliações anônimas\", onde vê as avaliações que ele mesmo enviou, avulsas e respostas, com a sala, o monitor, a data e a situação (Enviada, Editada ou Excluída). Por ali ele edita ou exclui cada avaliação (RN010). Cada avaliação tem o botão \"Ocultar\": o sistema pergunta se o aluno tem certeza e, se ele confirmar, a avaliação some da lista dele e não pode mais ser vista por ele. Ocultar não pode ser desfeito e não muda o que o professor e a coordenação veem."
    ]
   },
   {
    "cod": "RN012",
    "tit": "Sala arquivada",
    "linhas": [
     "Se a sala for arquivada (F04), as avaliações já enviadas continuam disponíveis para leitura, mas nenhuma avaliação nova pode ser enviada nem editada, e uma avaliação postada que ainda estava aberta fica encerrada."
    ]
   }
  ]
 }
};

# Documentação do AjudaNois

O AjudaNois é um sistema web de monitoria acadêmica. A coordenação adiciona os usuários e cadastra as matérias. O professor cria as salas e escolhe os monitores por processo seletivo. Na sala, professor e monitor publicam aulas, atividades, comunicados e materiais, fazem chamadas e conversam com os alunos. Os alunos avaliam o monitor de forma anônima. No fim do semestre, o monitor recebe um certificado.

Este arquivo resume o projeto inteiro: as funcionalidades, a arquitetura e, para cada item que o professor pede no trabalho, onde ele está no código.

| Documento | Para que serve |
|---|---|
| [README.md](README.md) | Como compilar e rodar, e o login do coordenador inicial |
| [funcionalidades_oficiais.md](funcionalidades_oficiais.md) | Regras completas de cada funcionalidade |
| [REGISTRO_IA.md](REGISTRO_IA.md) | Registro do uso de IA, uma linha por commit |
| [prototipo/](prototipo/) | Protótipos de alta fidelidade, um HTML por funcionalidade |
| [ajudanois/docs/](ajudanois/docs/) | Documentos do DDD: linguagem onipresente, mapa de histórias, `.cml` e `.dbml` |

## 1. Funcionalidades

Cada integrante responde pelas funcionalidades da tabela. A complexidade é a de cada funcionalidade no [funcionalidades_oficiais.md](funcionalidades_oficiais.md). Todas alteram dados; nenhuma é só leitura.

| Código | Funcionalidade | Responsável | Complexidade | O que faz |
|---|---|---|---|---|
| F01 | Gerenciamento de postagens | Aline | Difícil | A coordenação cadastra os tipos de postagem do mural, com nome e cor; pode alterar, desativar, reativar e excluir. Os tipos do sistema (Aula, Atividade, Comunicado, Material didático, Chamada, Avaliação, Extra) já vêm criados. |
| F02 | Gerenciar processo seletivo | Vagner | Difícil | O professor cria o processo seletivo de uma matéria, com datas, vagas, nota mínima e salas; monta o formulário de inscrição (versionado); avalia os candidatos, aprova ou reprova, aloca os aprovados nas salas e finaliza. |
| F03 | Executar processo seletivo | Aline | Difícil | O aluno envia o PDF do histórico acadêmico, confere as disciplinas extraídas, se inscreve respondendo ao formulário, acompanha o resultado e pode cancelar a inscrição. |
| F04 | Gerenciamento de salas | Júlia | Média | Professor e coordenação criam e editam salas; alunos entram por código, link do QR Code ou convite por e-mail; há saída, remoção de aluno, arquivamento e exclusão com restauração em 30 dias. |
| F05 | Atividades | Vagner | Difícil | Atividade com questões (múltipla escolha, caixas, texto curto, texto longo e PDF), pontos, gabarito, prazo e regras de atraso; entrega única do aluno; correção automática e manual, revisão e acompanhamento. |
| F06 | Publicação de postagens | Gabriel | Fácil | Mural da sala com aula, comunicado, material, extra e tipos personalizados; editar, fixar, excluir e marcar comunicado como lido. Atividades, chamadas e avaliações aparecem no mural com a etiqueta do tipo. |
| F07 | Canal de comunicação | David | Média | Conversa individual, chat da sala e comentários das postagens; enviar com anexo, responder, editar, excluir, ocultar (moderação), confirmação de leitura e contagem de não lidas. |
| F08 | Certificados de monitoria | David | Média | Certificado gerado no fim do semestre a partir das aprovações (a coordenação pode adiantar a geração para a apresentação); aval do professor ou da coordenação; recusa, reabertura, reemissão e cancelamento; PDF com assinatura e horas; verificação pública pelo código. |
| F09 | Gerenciamento de usuários | Gabriel | Fácil | A coordenação adiciona um usuário por vez (e-mail, papel, nome completo e matrícula do aluno), reenvia ou cancela o convite, remove e define as matérias do professor; no primeiro acesso a pessoa só cria a senha. O login é requisito do sistema, fora da F09. |
| F10 | Gerenciamento de matérias | Júlia | Média | Cadastro, alteração, professores, arquivamento e exclusão das matérias. |
| F11 | Registro de presença | Gabriel | Média | Chamada pelo link (o aluno marca "Estou presente") ou manual; ligada a uma aula do mural; encerrar, cancelar; painel "Minha presença" do aluno. |
| F12 | Relatório de monitoria | David | Fácil | O monitor escreve relatórios (rascunho e envio) com até 3 anexos PDF ou imagem; o professor da sala e a coordenação leem. |
| F13 | Avaliação | Júlia | Fácil | Avaliação avulsa (texto, uma por mês) e avaliação postada pelo professor (1 a 5 estrelas por monitor), sempre anônimas; o aluno edita, exclui e oculta as suas. |

### Quem vê o quê

Cada papel vê só o que pode alterar. O menu lateral, as abas da sala e os botões são filtrados pelas autorizações que o backend devolve em `GET /backend/autenticacao`.

| Papel | Vê no menu |
|---|---|
| Aluno | Minhas salas, Minha presença, Mensagens, Ver avaliações anônimas, Notificações por e-mail, Processos abertos, Histórico acadêmico |
| Monitor (aluno alocado em uma sala) | O mesmo do aluno, mais Relatórios de monitoria e Certificados |
| Professor | Minhas salas, Mensagens, Relatórios de monitoria, Certificados, Notificações por e-mail, Processos seletivos |
| Coordenação | Tudo do professor, mais a seção Administração: Usuários, Matérias, Tipos de postagem, Avaliações e Configurações de certificado |

Na sala, a aba Relatórios some para quem é só aluno, Avaliar aparece só para o aluno, e Pessoas só para quem convida, remove aluno ou gera código. Onde está: [navegacao.ts](ajudanois/ui-frontend/src/main/react/src/app/navegacao.ts), [MenuLateral.tsx](ajudanois/ui-frontend/src/main/react/src/app/layout/MenuLateral.tsx) e [AbasSala.tsx](ajudanois/ui-frontend/src/main/react/src/app/sala/AbasSala.tsx).

### Funcionalidade de cada tela

No topo de cada tela aparece o código e o nome da funcionalidade a que ela pertence (por exemplo, "F06 Publicação de postagens" no mural). O Início não pertence a nenhuma. A ligação entre o endereço da tela e a funcionalidade fica em `funcionalidadeDoCaminho`, em [navegacao.ts](ajudanois/ui-frontend/src/main/react/src/app/navegacao.ts), e a faixa em [FaixaFuncionalidade.tsx](ajudanois/ui-frontend/src/main/react/src/app/layout/FaixaFuncionalidade.tsx).

## 2. O que o professor pede e onde está

Fonte: slides "Trabalho em grupo" da disciplina.

| Exigência | Onde está no projeto |
|---|---|
| Sistema web que armazena dados em banco relacional | Spring Boot com JPA sobre o banco H2, que vem no framework D5 ([seção 6](#6-persistência-com-mapeamento-objeto-relacional)) |
| Cada integrante: 2 altas, ou 1 média e 2 baixas, ou 4 baixas | Tabela da [seção 1](#1-funcionalidades) |
| Funcionalidade completa, que não seja só leitura | Toda funcionalidade tem inclusão, alteração ou ação (coluna "O que faz" da seção 1) |
| Repositório no GitHub, público ou acessível ao professor | github.com/gabrielvictalino/AjudaNois (público) |
| Java; sugeridos Spring Boot, JPA e Angular ou Vaadin | Java 25, Spring Boot e Spring Data JPA pelo framework D5; o frontend é React, o mesmo usado pelo D5 do professor |
| Descrição do domínio com a linguagem onipresente | [linguagem-onipresente.md](ajudanois/docs/linguagem-onipresente.md) e o glossário da [seção 3](#3-ddd-os-quatro-níveis) |
| Mapa da história do usuário | [mapa-historias.md](ajudanois/docs/mapa-historias.md) |
| Protótipos de alta fidelidade | [prototipo/](prototipo/), um HTML por funcionalidade, abertos pelo [prototipo/index.html](prototipo/index.html) |
| Modelos dos subdomínios no Context Mapper (CML) | [mapa-contextos.cml](ajudanois/docs/mapa-contextos.cml), [projeto.cml](ajudanois/docs/projeto.cml) e um `projeto.cml` por subdomínio em `ajudanois/docs/<subdomínio>/` |
| Cenários de teste BDD | Um `.feature` por agregado, em português ([seção 7](#7-cenários-bdd-e-cucumber)) |
| Automação dos cenários com Cucumber | Step definitions em Java em cada `dominio-*/src/test/java` ([seção 7](#7-cenários-bdd-e-cucumber)) |
| Níveis preliminar, estratégico, tático e operacional do DDD | [Seção 3](#3-ddd-os-quatro-níveis) |
| Arquitetura limpa | Módulos Maven por camada ([seção 4](#4-arquitetura-limpa)) |
| 4 ou mais padrões entre Iterator, Decorator, Observer, Proxy, Strategy e Template method | Os 6 estão no código ([seção 5](#5-padrões-de-projeto)) |
| Persistência com mapeamento objeto-relacional | Entidades `*Jpa` e repositórios Spring Data JPA ([seção 6](#6-persistência-com-mapeamento-objeto-relacional)) |
| Camada de apresentação web | Backend REST e frontend React ([seção 8](#8-camada-de-apresentação-web)) |
| IA: declaração de não uso ou entrega das interações | [REGISTRO_IA.md](REGISTRO_IA.md), com o que a IA fez e o que o integrante decidiu em cada commit |

## 3. DDD: os quatro níveis

### Preliminar: o domínio e a linguagem

O domínio é a monitoria acadêmica de uma faculdade. Os termos abaixo são os mesmos na especificação, nos `.cml`, no código, nos testes e nas telas. O glossário completo está em [linguagem-onipresente.md](ajudanois/docs/linguagem-onipresente.md).

| Termo | Significado |
|---|---|
| Coordenador | Administra o sistema: adiciona usuários, cadastra matérias, tipos de postagem, horas e assinatura dos certificados |
| Professor | Leciona matérias, cria salas e processos seletivos |
| Aluno | Participa das salas e se inscreve nos processos seletivos |
| Monitor | Aluno aprovado em um processo seletivo e alocado em uma sala. Não é um papel de login: é a relação do aluno com a sala |
| Matéria | Disciplina oferecida, com código e nome |
| Sala | Turma de uma matéria, com professores, monitores e alunos |
| Processo seletivo | Seleção de monitores de uma matéria, com datas, vagas, formulário e salas |
| Histórico acadêmico | Disciplinas aprovadas do aluno, extraídas do PDF que ele envia |
| Inscrição | Candidatura do aluno a um processo seletivo, com as respostas do formulário |
| Tipo de postagem | Categoria das postagens do mural, com nome e cor |
| Postagem | Publicação no mural da sala |
| Atividade e Entrega | Postagem com questões e prazo, e a resposta única de cada aluno |
| Chamada | Registro de presença de uma monitoria |
| Conversa e Mensagem | Canal (individual, chat da sala ou comentários) e o texto trocado nele |
| Relatório de monitoria | Texto do monitor sobre a monitoria da sala |
| Avaliação | Opinião anônima do aluno sobre o monitor, avulsa ou em resposta à avaliação postada |
| Certificado | Documento de conclusão da monitoria, com horas e código público de verificação |

### Estratégico: subdomínios e mapa de contextos

| Subdomínio | Tipo | Módulo Maven | Agregados | Funcionalidades | Modelo CML |
|---|---|---|---|---|---|
| Administrativo | Suporte | `dominio-administrativo` | Usuario, Materia, Sala | F09, F10, F04 | [administrativo/projeto.cml](ajudanois/docs/administrativo/projeto.cml) |
| Seleção | Núcleo | `dominio-selecao` | ProcessoSeletivo, HistoricoAcademico, Inscricao | F02, F03 | [selecao/projeto.cml](ajudanois/docs/selecao/projeto.cml) |
| Sala | Núcleo | `dominio-sala` | TipoPostagem, Postagem, Atividade, Entrega, Chamada, RelatorioMonitoria, AvaliacaoAvulsa, AvaliacaoPostada | F01, F05, F06, F11, F12, F13 | [sala/projeto.cml](ajudanois/docs/sala/projeto.cml) |
| Comunicação | Suporte | `dominio-comunicacao` | Conversa, Mensagem e o envio de e-mails | F07 | [comunicacao/projeto.cml](ajudanois/docs/comunicacao/projeto.cml) |
| Certificação | Suporte | `dominio-certificacao` | Certificado, Assinatura, ConfiguracaoHoras | F08 | [certificacao/projeto.cml](ajudanois/docs/certificacao/projeto.cml) |
| Compartilhado | Núcleo compartilhado | `dominio-compartilhado` | Papéis e eventos de domínio | todas | [compartilhado/projeto.cml](ajudanois/docs/compartilhado/projeto.cml) |

O [mapa de contextos](ajudanois/docs/mapa-contextos.cml) mostra as relações: seleção, sala, comunicação e certificação são downstream do administrativo (usam usuário, matéria e sala); certificação também é downstream da seleção (monitor aprovado). Não há ciclo entre os módulos.

### Tático: blocos de construção

Cada agregado segue as convenções do D5 ([ajudanois/AGENTS.md](ajudanois/AGENTS.md)): uma entidade raiz, objetos de valor, um serviço de domínio e um repositório, com referências entre agregados só pelo identificador. Exemplo completo, a atividade da F05:

| Bloco | Arquivo |
|---|---|
| Agregado (raiz) | [Atividade.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/atividade/Atividade.java) |
| Objeto de valor | [RegraAtraso.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/atividade/RegraAtraso.java) |
| Serviço de domínio | [AtividadeServico.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/atividade/AtividadeServico.java) |
| Repositório (porta, SPI) | pacote [atividade/spi](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/atividade/spi/) |
| Evento de domínio (da postagem, F06) | [PostagemPublicada.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/postagem/PostagemPublicada.java) |

### Operacional: o código

O nível operacional é o próprio código Java e React, organizado pela arquitetura da seção 4, com os pacotes `br.com.ajudanois.ajudanois.<camada>.<subdomínio>.<agregado>`. O modelo do banco está em [projeto.dbml](ajudanois/docs/projeto.dbml).

## 4. Arquitetura limpa

As dependências só apontam para dentro: a interface depende da aplicação, que depende do domínio. A infraestrutura implementa as portas (pacotes `spi`) do domínio e da aplicação. O domínio não conhece Spring nem JPA, por isso é testado com dublês, sem banco.

| Módulo Maven | Camada | Conteúdo | Exemplo (F05) |
|---|---|---|---|
| `dominio-*` | Domínio | Agregados, objetos de valor, serviços de domínio, eventos, portas `spi` e cenários Cucumber | [dominio-sala/.../atividade](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/atividade/) |
| `aplicacao` | Aplicação | Serviços de aplicação, consultas e projeções (CQRS: leitura separada da escrita) | [AtividadeAplicacaoServico.java](ajudanois/aplicacao/src/main/java/br/com/ajudanois/ajudanois/aplicacao/sala/atividade/AtividadeAplicacaoServico.java) |
| `infraestrutura` | Infraestrutura | Entidades JPA, repositórios Spring Data, PDF com PDFBox, envio de e-mail (SMTP), publicador de eventos | [AtividadeRepositorio.java](ajudanois/infraestrutura/src/main/java/br/com/ajudanois/ajudanois/infraestrutura/sala/atividade/AtividadeRepositorio.java) |
| `ui-backend` | Interface | Controladores REST em `/backend/...` e segurança | [AtividadeControlador.java](ajudanois/ui-backend/src/main/java/br/com/ajudanois/ajudanois/ui/backend/sala/atividade/AtividadeControlador.java) |
| `ui-frontend` | Interface | Aplicação React, uma página com URL própria por tela | [app/atividade/](ajudanois/ui-frontend/src/main/react/src/app/atividade/) |

Os nomes `ui-backend` e `ui-frontend` seguem as convenções do site do D5 (d5.sauloaraujo.dev), que substituem os `apresentacao-*` do repositório antigo do professor.

## 5. Padrões de projeto

O professor pede pelo menos 4. O projeto usa os 6.

### Iterator

Percorre uma coleção sem expor a lista interna.

| Onde | Arquivo |
|---|---|
| Perguntas do formulário do processo seletivo (F02 e F03) | [IteradorPerguntas.java](ajudanois/dominio-selecao/src/main/java/br/com/ajudanois/ajudanois/dominio/selecao/processoseletivo/IteradorPerguntas.java), criado por `Formulario.iterator()` em [Formulario.java](ajudanois/dominio-selecao/src/main/java/br/com/ajudanois/ajudanois/dominio/selecao/processoseletivo/Formulario.java) |
| Uso do iterador das perguntas | [ProcessoSeletivoAplicacaoServico.java](ajudanois/aplicacao/src/main/java/br/com/ajudanois/ajudanois/aplicacao/selecao/processoseletivo/ProcessoSeletivoAplicacaoServico.java) e [InscricaoAplicacaoServico.java](ajudanois/aplicacao/src/main/java/br/com/ajudanois/ajudanois/aplicacao/selecao/inscricao/InscricaoAplicacaoServico.java) |
| Questões da atividade, com o número de cada uma (F05) | [IteradorQuestoes.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/atividade/IteradorQuestoes.java), criado por `Atividade.percorrerQuestoes()` |

### Decorator

Acrescenta comportamento ao envio de e-mail sem mudar o notificador.

| Papel no padrão | Arquivo |
|---|---|
| Componente | [INotificadorEmail.java](ajudanois/dominio-comunicacao/src/main/java/br/com/ajudanois/ajudanois/dominio/comunicacao/notificacao/spi/INotificadorEmail.java) |
| Decorador que manda o e-mail de verdade pelo SMTP (Gmail) e depois o guarda | [NotificadorEmailSmtp.java](ajudanois/infraestrutura/src/main/java/br/com/ajudanois/ajudanois/infraestrutura/comunicacao/notificacao/NotificadorEmailSmtp.java) |
| Componente concreto (grava no histórico de envios) | [NotificadorEmailHistorico.java](ajudanois/infraestrutura/src/main/java/br/com/ajudanois/ajudanois/infraestrutura/comunicacao/notificacao/NotificadorEmailHistorico.java) |
| Decorador abstrato | [NotificadorEmailDecorador.java](ajudanois/dominio-comunicacao/src/main/java/br/com/ajudanois/ajudanois/dominio/comunicacao/notificacao/NotificadorEmailDecorador.java) |
| Decorador que tenta de novo em caso de falha | [NotificadorEmailComNovaTentativa.java](ajudanois/dominio-comunicacao/src/main/java/br/com/ajudanois/ajudanois/dominio/comunicacao/notificacao/NotificadorEmailComNovaTentativa.java) |
| Decorador que registra no log | [NotificadorEmailComRegistro.java](ajudanois/dominio-comunicacao/src/main/java/br/com/ajudanois/ajudanois/dominio/comunicacao/notificacao/NotificadorEmailComRegistro.java) |
| Montagem da pilha de decoradores | [NotificacaoConfiguracao.java](ajudanois/infraestrutura/src/main/java/br/com/ajudanois/ajudanois/infraestrutura/comunicacao/notificacao/NotificacaoConfiguracao.java) |
| Testes | [NotificadorEmailDecoradoresTest.java](ajudanois/dominio-comunicacao/src/test/java/br/com/ajudanois/ajudanois/dominio/comunicacao/notificacao/NotificadorEmailDecoradoresTest.java) |

### Observer

Quem gera um evento não conhece quem é avisado. As funcionalidades publicam eventos de domínio, e o ouvinte de e-mail os recebe e manda os e-mails.

| Papel no padrão | Arquivo |
|---|---|
| Evento (assunto) | [IEventoDominio.java](ajudanois/dominio-compartilhado/src/main/java/br/com/ajudanois/ajudanois/dominio/evento/IEventoDominio.java) |
| Observador | [IOuvinteEvento.java](ajudanois/dominio-compartilhado/src/main/java/br/com/ajudanois/ajudanois/dominio/evento/IOuvinteEvento.java) |
| Publicador (porta e implementação) | [IPublicadorEventos.java](ajudanois/dominio-compartilhado/src/main/java/br/com/ajudanois/ajudanois/dominio/evento/IPublicadorEventos.java) e [PublicadorEventos.java](ajudanois/infraestrutura/src/main/java/br/com/ajudanois/ajudanois/infraestrutura/evento/PublicadorEventos.java) |
| Observador concreto (manda o e-mail) | [OuvinteEventoEmail.java](ajudanois/dominio-comunicacao/src/main/java/br/com/ajudanois/ajudanois/dominio/comunicacao/notificacao/OuvinteEventoEmail.java) |
| Quem publica | `ProcessoSeletivoServico` (F02: `ResultadoProcessoSeletivo`, `MonitorAprovado`, `ProcessoSeletivoCancelado`), `UsuarioServico` (F09: `ConviteAcessoEnviado`), `SalaServico` (F04: `ConviteSalaEnviado`), `PostagemServico` (F06: `PostagemPublicada`), `CertificadoServico` (F08: `CertificadoAprovado`, `CertificadoRecusado`, `CertificadoReemitido`, `CertificadoCancelado`) |

### Proxy

Proxy de proteção do anonimato das avaliações (F13): quem lê recebe a avaliação sem o autor; só o serviço de domínio vê o autor, para o limite mensal e para o aluno mexer nas suas.

| Papel no padrão | Arquivo |
|---|---|
| Assunto | [IAvaliacao.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/avaliacao/IAvaliacao.java) |
| Proxy | [AvaliacaoAnonima.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/avaliacao/AvaliacaoAnonima.java) |
| Assuntos reais | [AvaliacaoAvulsa.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/avaliacaoavulsa/AvaliacaoAvulsa.java) e [RespostaAvaliacao.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/avaliacaopostada/RespostaAvaliacao.java) |
| Quem entrega pelo proxy | [AvaliacaoAvulsaServico.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/avaliacaoavulsa/AvaliacaoAvulsaServico.java) e [AvaliacaoPostadaServico.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/avaliacaopostada/AvaliacaoPostadaServico.java) |

### Strategy

Comportamentos que variam são trocados sem `if` espalhado.

| Onde | Interface (estratégia) | Estratégias concretas |
|---|---|---|
| Penalidade por atraso da atividade (F05) | [IPenalidadeAtraso.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/atividade/IPenalidadeAtraso.java), escolhida por [TipoPenalidade.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/atividade/TipoPenalidade.java) | [SemPenalidade.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/atividade/SemPenalidade.java), [PenalidadePorDia.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/atividade/PenalidadePorDia.java), [PenalidadeNotaMaxima.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/atividade/PenalidadeNotaMaxima.java) |
| Forma de registro da chamada (F11) | [IRegistroPresenca.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/chamada/IRegistroPresenca.java), escolhida por [FormaRegistro.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/chamada/FormaRegistro.java) | [RegistroPeloLink.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/chamada/RegistroPeloLink.java), [RegistroManual.java](ajudanois/dominio-sala/src/main/java/br/com/ajudanois/ajudanois/dominio/sala/chamada/RegistroManual.java) |
| Extração do histórico por formato de PDF (F03) | [IFormatoHistorico.java](ajudanois/dominio-selecao/src/main/java/br/com/ajudanois/ajudanois/dominio/selecao/historico/IFormatoHistorico.java), usada por [HistoricoAcademicoServico.java](ajudanois/dominio-selecao/src/main/java/br/com/ajudanois/ajudanois/dominio/selecao/historico/HistoricoAcademicoServico.java) | [FormatoHistoricoAtual.java](ajudanois/dominio-selecao/src/main/java/br/com/ajudanois/ajudanois/dominio/selecao/historico/FormatoHistoricoAtual.java), [FormatoHistoricoAnterior.java](ajudanois/dominio-selecao/src/main/java/br/com/ajudanois/ajudanois/dominio/selecao/historico/FormatoHistoricoAnterior.java) |

### Template method

O roteiro é fixo na classe-mãe, e as subclasses preenchem os passos.

| Onde | Classe-mãe (roteiro) | Subclasses (passos) |
|---|---|---|
| PDF do certificado (F08): página em paisagem, título, texto, dados, assinatura e código, sempre nessa ordem | [ModeloPdfCertificado.java](ajudanois/dominio-certificacao/src/main/java/br/com/ajudanois/ajudanois/dominio/certificacao/certificado/ModeloPdfCertificado.java) | [PdfCertificadoPdfBox.java](ajudanois/infraestrutura/src/main/java/br/com/ajudanois/ajudanois/infraestrutura/certificacao/certificado/PdfCertificadoPdfBox.java) |
| Ações dos agregados: `incluir`, `alterar` e `excluir` validam e gravam sempre na mesma ordem | `AgregadoServicoAbstrato`, do framework D5 | Os 17 serviços de domínio, que sobrescrevem `validarInclusao`, `validarAlteracao` e `validarExclusao`; por exemplo [MateriaServico.java](ajudanois/dominio-administrativo/src/main/java/br/com/ajudanois/ajudanois/dominio/administrativo/materia/MateriaServico.java) e [ProcessoSeletivoServico.java](ajudanois/dominio-selecao/src/main/java/br/com/ajudanois/ajudanois/dominio/selecao/processoseletivo/ProcessoSeletivoServico.java) |

## 6. Persistência com mapeamento objeto-relacional

O módulo `infraestrutura` mapeia cada agregado para tabelas com JPA (Hibernate). O banco é o H2 em memória, como no tutorial do D5: as tabelas são criadas a partir das entidades a cada execução, e os dados de exemplo são carregados ao iniciar.

| Peça | Exemplo |
|---|---|
| Entidade JPA (60 no projeto) | [AtividadeJpa.java](ajudanois/infraestrutura/src/main/java/br/com/ajudanois/ajudanois/infraestrutura/sala/atividade/AtividadeJpa.java), com as filhas [QuestaoJpa.java](ajudanois/infraestrutura/src/main/java/br/com/ajudanois/ajudanois/infraestrutura/sala/atividade/QuestaoJpa.java) e [OpcaoJpa.java](ajudanois/infraestrutura/src/main/java/br/com/ajudanois/ajudanois/infraestrutura/sala/atividade/OpcaoJpa.java) |
| Objeto de valor embutido | [AnexoRelatorioJpa.java](ajudanois/infraestrutura/src/main/java/br/com/ajudanois/ajudanois/infraestrutura/sala/relatoriomonitoria/AnexoRelatorioJpa.java) (`@Embeddable` em uma `@ElementCollection`) |
| Interface Spring Data | [IAtividadeRepositorioJpa.java](ajudanois/infraestrutura/src/main/java/br/com/ajudanois/ajudanois/infraestrutura/sala/atividade/IAtividadeRepositorioJpa.java) |
| Repositório que converte entre agregado e entidade | [AtividadeRepositorio.java](ajudanois/infraestrutura/src/main/java/br/com/ajudanois/ajudanois/infraestrutura/sala/atividade/AtividadeRepositorio.java) |
| Consultas da aplicação (CQRS) | [AtividadeAplicacaoRepositorio.java](ajudanois/infraestrutura/src/main/java/br/com/ajudanois/ajudanois/infraestrutura/sala/atividade/AtividadeAplicacaoRepositorio.java) |
| Testes de repositório (`@DataJpaTest`) | [AtividadeRepositorioTest.java](ajudanois/infraestrutura/src/test/java/br/com/ajudanois/ajudanois/infraestrutura/sala/atividade/AtividadeRepositorioTest.java) |
| Modelo do banco | [projeto.dbml](ajudanois/docs/projeto.dbml), e um `projeto.dbml` por subdomínio |

## 7. Cenários BDD e Cucumber

Os cenários estão em português (Gherkin) e cobrem as regras do [funcionalidades_oficiais.md](funcionalidades_oficiais.md). As step definitions ficam em `dominio-<subdomínio>/src/test/java`, ao lado de cada agregado, e rodam no `mvn install`.

| Subdomínio | Arquivos `.feature` |
|---|---|
| Administrativo | [usuario](ajudanois/dominio-administrativo/src/test/resources/features/usuario.feature), [materia](ajudanois/dominio-administrativo/src/test/resources/features/materia.feature), [sala](ajudanois/dominio-administrativo/src/test/resources/features/sala.feature) |
| Seleção | [processo-seletivo](ajudanois/dominio-selecao/src/test/resources/features/processo-seletivo.feature), [historico_academico](ajudanois/dominio-selecao/src/test/resources/features/historico_academico.feature), [inscricao](ajudanois/dominio-selecao/src/test/resources/features/inscricao.feature) |
| Sala | [tipo-postagem](ajudanois/dominio-sala/src/test/resources/features/tipo-postagem.feature), [postagem](ajudanois/dominio-sala/src/test/resources/features/postagem.feature), [atividade](ajudanois/dominio-sala/src/test/resources/features/atividade.feature), [chamada](ajudanois/dominio-sala/src/test/resources/features/chamada.feature), [relatorio-monitoria](ajudanois/dominio-sala/src/test/resources/features/relatorio-monitoria.feature), [avaliacao-avulsa](ajudanois/dominio-sala/src/test/resources/features/avaliacao-avulsa.feature), [avaliacao-postada](ajudanois/dominio-sala/src/test/resources/features/avaliacao-postada.feature) |
| Comunicação | [conversa](ajudanois/dominio-comunicacao/src/test/resources/features/conversa.feature), [mensagem](ajudanois/dominio-comunicacao/src/test/resources/features/mensagem.feature) |
| Certificação | [certificado](ajudanois/dominio-certificacao/src/test/resources/features/certificado.feature), [configuracao-certificado](ajudanois/dominio-certificacao/src/test/resources/features/configuracao-certificado.feature) |

Exemplo de automação: [AtividadeStepDefinitions.java](ajudanois/dominio-sala/src/test/java/br/com/ajudanois/ajudanois/dominio/sala/atividade/AtividadeStepDefinitions.java).

## 8. Camada de apresentação web

- **Backend REST** (`ui-backend`): 30 controladores, um por agregado, em `/backend/<subdomínio>/<agregado>`, com Spring Security (login por e-mail e senha, sessão por cookie). As autorizações de cada usuário saem em [AutenticacaoControlador.java](ajudanois/ui-backend/src/main/java/br/com/ajudanois/ajudanois/ui/backend/seguranca/AutenticacaoControlador.java).
- **Frontend** (`ui-frontend`): React 19 com React Router, TanStack Query, React Hook Form e React Bootstrap. Cada tela é uma página com URL própria, no padrão `/<subdomínio>/<agregado>/pesquisa`, `/inclusao`, `/:id/visualizacao`, `/:id/alteracao` e uma rota por ação. As rotas estão em [rotas.tsx](ajudanois/ui-frontend/src/main/react/src/app/rotas.tsx), e os testes de tela (Vitest), nos arquivos `*.test.tsx`.

## 9. Como rodar

Os passos completos, com o coordenador inicial e os e-mails, estão no [README.md](README.md). Resumo, dentro da pasta `ajudanois/`:

```powershell
mvn clean install
```

```powershell
mvn spring-boot:test-run -pl ui-backend
```

E, em outro terminal, em `ajudanois/ui-frontend/src/main/react`:

```powershell
npm start
```

O sistema abre em http://localhost:4200. O coordenador inicial entra com coord@email.com e a senha `senha`; os e-mails dele vão para o endereço da variável `AJUDANOIS_COORDENADOR`.

## 10. Uso de IA

O grupo usou IA no desenvolvimento. Cada commit tem uma linha no [REGISTRO_IA.md](REGISTRO_IA.md) com o que a IA fez, as decisões do integrante e os arquivos afetados. Esse registro é a entrega das interações pedida pelo professor.

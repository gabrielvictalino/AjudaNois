# Planejamento do projeto AjudaNois

Plano de construção do sistema AjudaNois (monitoria acadêmica) no código Java da pasta `ajudanois/`, do ambiente à entrega. A especificação oficial de cada funcionalidade está em [funcionalidades_oficiais.md](funcionalidades_oficiais.md), e o protótipo navegável, em [prototipo/](prototipo/).

## 1. O que o professor exige

Fonte: slides "Trabalho em grupo" (sma@cesar.school).

| Exigência | Como o projeto atende | Onde fica |
|---|---|---|
| Sistema web que guarda dados em banco relacional | Spring Boot com JPA e banco H2, que já vem no framework D5 | `ajudanois/infraestrutura` |
| Cada integrante: 2 funcionalidades altas, ou 1 média e 2 baixas, ou 4 baixas | Divisão da seção 3 | este arquivo |
| Funcionalidade completa, que não seja só leitura | Toda funcionalidade tem inclusão, alteração ou ação, e não apenas consulta | seção 6 |
| Repositório no GitHub, público ou acessível por `@profsauloaraujo` | github.com/gabrielvictalino/AjudaNois | — |
| Java, com Spring Boot e JPA sugeridos | Java 25 com Spring Boot e Spring Data JPA, pelo framework D5. O frontend é React, o mesmo do D5 do professor, no lugar de Angular ou Vaadin | `ajudanois/` |
| Descrição do domínio com a linguagem onipresente | Glossário da seção 2 e textos das funcionalidades | este arquivo e `funcionalidades_oficiais.md` |
| Mapa da história do usuário | Mapa com atividades, tarefas, histórias e papéis | `ajudanois/docs/mapa-historias.md` |
| Protótipos de alta fidelidade | Já feitos | `prototipo/` e artefato publicado |
| Modelo dos subdomínios no Context Mapper (CML) | Um arquivo por subdomínio, pela numeração oficial, e o mapa de contextos | `ajudanois/docs/<subdomínio>/projeto.cml` |
| Cenários de teste BDD | Um `.feature` por funcionalidade | `ajudanois/dominio-<subdomínio>/src/test/resources/features/` |
| Automação dos cenários com Cucumber | Step definitions em Java | `ajudanois/dominio-<subdomínio>/src/test/java/` |
| Níveis preliminar, estratégico, tático e operacional do DDD | Preliminar: domínio e glossário. Estratégico: subdomínios e mapa de contextos. Tático: agregados, entidades, objetos de valor, serviços e repositórios. Operacional: código | seções 2, 4 e 5 |
| Arquitetura limpa | Camadas do D5: domínio, aplicação, infraestrutura e interface, com SPIs | seção 4 |
| 4 ou mais padrões entre Iterator, Decorator, Observer, Proxy, Strategy e Template method | Seis padrões planejados na seção 7 | seção 7 |
| Persistência com mapeamento objeto-relacional | Entidades `*Jpa` e repositórios Spring Data JPA | `ajudanois/infraestrutura` |
| Camada de apresentação web | Frontend React com telas próprias para cada funcionalidade | `ajudanois/ui-frontend` |
| IA: declaração de não uso ou entrega das interações | Registro de cada uso no [REGISTRO_IA.md](REGISTRO_IA.md), atualizado a cada commit | `REGISTRO_IA.md` |

Documentos do DDD:

- [Linguagem onipresente](ajudanois/docs/linguagem-onipresente.md): glossário do domínio.
- [Mapa da história do usuário](ajudanois/docs/mapa-historias.md).
- [Mapa de contextos](ajudanois/docs/mapa-contextos.cml) e domínio com os subdomínios no [núcleo compartilhado](ajudanois/docs/compartilhado/projeto.cml).
- Modelos por subdomínio: [administrativo](ajudanois/docs/administrativo/projeto.cml), [selecao](ajudanois/docs/selecao/projeto.cml), [sala](ajudanois/docs/sala/projeto.cml), [comunicacao](ajudanois/docs/comunicacao/projeto.cml) e [certificacao](ajudanois/docs/certificacao/projeto.cml).

## 2. Domínio e linguagem onipresente

O AjudaNois organiza a monitoria acadêmica de uma faculdade. A coordenação autoriza quem entra e cadastra as matérias. Professores criam as salas onde a monitoria acontece e escolhem os monitores por processos seletivos. Na sala, professor e monitor publicam aulas, atividades, comunicados e materiais, fazem chamadas, conversam com os alunos e são avaliados. No fim do semestre, o monitor recebe um certificado.

| Termo | Significado |
|---|---|
| Coordenador | Usuário que administra o sistema: autoriza e-mails, cadastra matérias, tipos de postagem, horas e assinatura dos certificados |
| Professor | Usuário que leciona matérias, cria salas e processos seletivos |
| Aluno | Usuário que participa das salas e se inscreve nos processos seletivos |
| Monitor | Aluno aprovado em um processo seletivo e alocado em uma sala. Não é um papel de login: é uma relação entre o aluno e a sala |
| Matéria | Disciplina oferecida, com código e nome (F10) |
| Sala | Turma do Classroom de uma matéria, com professores, monitores e alunos (F04) |
| Processo seletivo | Seleção de monitores de uma matéria, com datas, vagas, formulário e salas (F02) |
| Histórico acadêmico | Disciplinas aprovadas do aluno, extraídas do PDF que ele envia (F03) |
| Inscrição | Candidatura do aluno a um processo seletivo, com as respostas do formulário (F03) |
| Tipo de postagem | Categoria das postagens do mural, com nome e cor (F01) |
| Postagem | Publicação no mural da sala: aula, atividade, comunicado, material, chamada, avaliação, extra ou tipo personalizado (F06) |
| Atividade | Postagem com questões, pontos, prazo e entregas dos alunos (F05) |
| Chamada | Registro de presença de uma monitoria, pelo link ou manual (F11) |
| Mensagem | Texto trocado em conversa individual, comentário de postagem ou chat da sala (F07) |
| Relatório de monitoria | Texto do monitor sobre a monitoria da sala, lido pelo professor e pela coordenação (F12) |
| Avaliação | Opinião anônima do aluno sobre o monitor: a avulsa, só texto, e a resposta à avaliação postada pelo professor, com estrelas. O aluno pode editar, excluir e ocultar as próprias avaliações (F13) |
| Certificado | Documento de conclusão da monitoria, com horas e código público de verificação (F08) |

## 3. Divisão das funcionalidades

Com a permissão do professor e dos colegas, o Vagner programa o sistema conversando com os outros integrantes. A nota continua sendo dada por funcionalidade a cada estudante, conforme esta tabela.

| Integrante | Funcionalidades | Complexidade combinada no grupo |
|---|---|---|
| Aline | F09 Gerenciamento de usuários, F10 Gerenciamento de matérias, F11 Registro de presença | baixa, média, média |
| David | F04 Gerenciamento de salas, F07 Canal de comunicação, F08 Certificados de monitoria | média, difícil, média |
| Carioca | F05 Atividades, F06 Publicação de postagens, F01 Gerenciamento de postagens | alta, média, fácil |
| Vagner | F02 Gerenciar processo seletivo, F03 Executar processo seletivo | difícil, difícil |
| Júlia | F12 Relatório de monitoria, F13 Avaliação | fácil, fácil |
| A definir | EX01 Notificações por e-mail (extra) | — |

Pendente: decidir quem fica com a EX01 e alinhar as complexidades desta tabela com as do `funcionalidades_oficiais.md`, que em alguns casos estão diferentes (por exemplo, F04 e F09 estão como Difícil lá).

## 4. Arquitetura

### 4.1 Camadas (arquitetura limpa com o framework D5)

| Módulo Maven | Camada | Conteúdo |
|---|---|---|
| `dominio-compartilhado` | Domínio | Papéis de autorização (`Autorizacao`: COORDENADOR, PROFESSOR, ALUNO) e objetos de valor comuns |
| `dominio-<subdomínio>` | Domínio | Agregados, entidades, objetos de valor, serviços de domínio, interfaces de repositório (SPI) e testes Cucumber |
| `aplicacao` | Aplicação | Projeções, consultas, ordenações e serviços de aplicação (CQRS: leitura separada da escrita) |
| `infraestrutura` | Infraestrutura | Entidades `*Jpa`, interfaces Spring Data JPA, implementações dos repositórios, envio de e-mail e extração do PDF |
| `ui-backend` | Interface | Controladores REST (`/backend/...`) e segurança |
| `ui-frontend` | Interface | Aplicação React, com uma rota para cada tela |

As dependências só apontam para dentro: interface → aplicação → domínio, e a infraestrutura implementa as SPIs do domínio e da aplicação.

### 4.2 Subdomínios

Hoje o projeto tem um único módulo `dominio-ajudanois`, e os `.cml` de `ajudanois/docs/` seguem uma numeração antiga (Monitoria, Aula, Recomendação). Eles serão refeitos assim:

| Subdomínio | Tipo | Agregados | Funcionalidades |
|---|---|---|---|
| `administrativo` | Suporte | Usuario, Materia, Sala | F09, F10, F04 |
| `selecao` | Núcleo | ProcessoSeletivo, HistoricoAcademico, Inscricao | F02, F03 |
| `sala` | Núcleo | TipoPostagem, Postagem, Atividade, Entrega, Chamada, RelatorioMonitoria, AvaliacaoAvulsa, AvaliacaoPostada | F01, F06, F05, F11, F12, F13 |
| `comunicacao` | Suporte | Conversa, Mensagem | F07, EX01 |
| `certificacao` | Suporte | Certificado, Assinatura, ConfiguracaoHoras | F08 |

Mapa de contextos: `selecao`, `sala`, `comunicacao` e `certificacao` são downstream de `administrativo`, porque usam usuário, matéria e sala. `certificacao` também é downstream de `sala` (presenças e horas) e de `selecao` (monitor aprovado). Os módulos Maven passam a ser `dominio-administrativo`, `dominio-selecao`, `dominio-sala`, `dominio-comunicacao` e `dominio-certificacao`, sem ciclo entre eles.

### 4.3 Pacotes (convenção do AGENTS.md)

Para o agregado **A** do subdomínio **S**:

- domínio: `br.com.ajudanois.ajudanois.dominio.S.A`, e o repositório em `...A.spi`;
- aplicação: `br.com.ajudanois.ajudanois.aplicacao.S.A`;
- infraestrutura: `br.com.ajudanois.ajudanois.infraestrutura.S.A`;
- controlador: `br.com.ajudanois.ajudanois.ui.backend.S.A`, com `@RequestMapping(Backend.PREFIXO + "S/a")`.

## 5. Site integrado: navegação e telas

O site é um sistema único. Não há uma página com a lista de funcionalidades: cada botão que a pessoa clica leva a uma página própria (uma rota do React Router com URL própria), nunca a um pop-up. Diálogos ficam só para confirmações curtas, como "Confirmar exclusão".

### 5.1 Estrutura da tela

- **Barra superior:** logo, nome da pessoa, papel e botão Sair.
- **Menu lateral**, que muda conforme o papel. Cada item é uma página:

| Item do menu | Para quem | Página | Funcionalidade |
|---|---|---|---|
| Início | todos | `/inicio`: salas da pessoa, pendências (avaliação para responder, atividade com prazo, inscrição em andamento) e atalhos | — |
| Minhas salas | todos | `/administrativo/sala/pesquisa` | F04 |
| Processos seletivos | professor, coordenador | `/selecao/processo-seletivo/pesquisa` | F02 |
| Seleção de monitores | aluno | `/selecao/inscricao/pesquisa` (processos abertos e minhas inscrições) | F03 |
| Histórico acadêmico | aluno | `/selecao/historico-academico/visualizacao` | F03 |
| Mensagens | todos | `/comunicacao/conversa/pesquisa` | F07 |
| Certificados | monitor, professor, coordenador | `/certificacao/certificado/pesquisa` | F08 |
| Relatórios de monitoria | professor, coordenador | `/sala/relatorio-monitoria/pesquisa` (todas as salas) | F12 |
| Avaliações | coordenador | `/sala/avaliacao/pesquisa` (avulsas e postadas de todas as salas) | F13 |
| Ver avaliações anônimas | aluno | `/sala/avaliacao/minhas` (as avaliações do próprio aluno, com editar, excluir e ocultar) | F13 |
| Usuários | coordenador | `/administrativo/usuario/pesquisa` | F09 |
| Matérias | coordenador | `/administrativo/materia/pesquisa` | F10 |
| Tipos de postagem | coordenador | `/sala/tipo-postagem/pesquisa` | F01 |
| Configurações de certificado | coordenador | `/certificacao/configuracao/visualizacao` | F08 |

- **Página da sala** (`/administrativo/sala/:id/visualizacao`): cabeçalho com nome, matéria, professores e monitores, e uma barra de abas. Cada aba é uma página com URL própria:

| Aba | Página | Funcionalidade |
|---|---|---|
| Mural | `/sala/postagem/pesquisa?sala=:id` | F06, F01 |
| Atividades | `/sala/atividade/pesquisa?sala=:id` | F05 |
| Presença | `/sala/chamada/pesquisa?sala=:id` | F11 |
| Chat da sala | `/comunicacao/conversa/:id/visualizacao` | F07 |
| Relatórios | `/sala/relatorio-monitoria/pesquisa?sala=:id` (monitor, professor e coordenação) | F12 |
| Avaliar | `/sala/avaliacao-avulsa/inclusao?sala=:id` (só aluno) | F13 |
| Pessoas | `/administrativo/sala/:id/participantes` | F04 |

- **Página de verificação pública de certificado** (`/certificacao/certificado/verificacao?codigo=`), fora do login (F08).

### 5.2 Padrão das rotas de cada agregado

Segue a skill `desenvolver-frontend`: `/S/A/pesquisa`, `/S/A/inclusao`, `/S/A/:id/visualizacao`, `/S/A/:id/alteracao`, `/S/A/:id/exclusao`, e uma rota por ação extra (por exemplo, `/selecao/processo-seletivo/:id/formulario`). Cada rota tem um GET no backend com o mesmo caminho, prefixado por `/backend`, e cada ação, um POST.

## 6. Agregados, telas e ações por funcionalidade

Visão de cada funcionalidade. As regras completas estão no `funcionalidades_oficiais.md`.

| Funcionalidade | Agregados | Telas (rotas) | Ações que alteram dados |
|---|---|---|---|
| F09 Usuários | Usuario, EmailAutorizado | pesquisa, autorização de e-mails em lote, primeiro acesso, login, matérias do professor | autorizar, convidar, criar senha, remover, editar matérias |
| F10 Matérias | Materia | pesquisa, inclusão, alteração, professores da matéria | incluir, alterar, arquivar, desarquivar, excluir, retirar professor |
| F04 Salas | Sala | pesquisa, inclusão, visualização, alteração, participantes, entrada por código ou QR Code, excluídas recentemente | criar, alterar, gerar código, convidar por e-mail, entrar, sair, remover aluno, arquivar, excluir, restaurar |
| F02 Processo seletivo | ProcessoSeletivo (com Formulario versionado) | pesquisa, inclusão, alteração, formulário, inscrições, avaliação do candidato | incluir, alterar, cancelar, excluir, salvar formulário, aprovar, reprovar, alocar nas salas, finalizar |
| F03 Execução | HistoricoAcademico, Inscricao | histórico (envio e conferência), processos abertos, inscrição (formulário), minhas inscrições | enviar histórico, confirmar extração, inscrever, cancelar inscrição |
| F01 Tipos de postagem | TipoPostagem | pesquisa, inclusão, alteração | incluir, alterar, desativar, reativar, excluir |
| F06 Postagens | Postagem | mural, inclusão (campos por tipo), visualização, alteração | publicar, alterar, fixar, excluir, marcar comunicado como lido |
| F05 Atividades | Atividade, Entrega | pesquisa, inclusão, visualização, entrega, correção, acompanhamento | publicar, alterar, entregar, corrigir, revisar correção, excluir |
| F11 Presença | Chamada | pesquisa, abertura, presença pelo link, lista de presenças, painel do aluno | abrir chamada, marcar presença, marcar ou retirar manualmente, encerrar, cancelar |
| F07 Comunicação | Conversa, Mensagem | lista de conversas, conversa individual, chat da sala, comentários da postagem | enviar, responder, editar, excluir, ocultar (moderação), marcar como lida |
| F08 Certificados | Certificado, Assinatura, ConfiguracaoHoras | pesquisa, visualização com PDF, aval, assinatura, configuração de horas, verificação pública | gerar, aprovar, recusar, reabrir, reemitir, cancelar, cadastrar assinatura, configurar horas |
| F12 Relatório | RelatorioMonitoria | pesquisa, inclusão, alteração do rascunho, visualização | salvar rascunho, enviar, excluir |
| F13 Avaliação | AvaliacaoAvulsa, AvaliacaoPostada | fazer avaliação, postar avaliação, responder, acompanhamento, ver avaliações anônimas, pesquisa da coordenação | enviar avulsa, postar, responder, editar, excluir, ocultar |
| EX01 Notificações | (serviço, sem agregado) | aceite no primeiro acesso | enviar e-mail quando um evento acontece |

## 7. Padrões de projeto

O professor pede pelo menos 4. O plano usa 6, cada um em um lugar onde faz sentido:

| Padrão | Onde | Por quê |
|---|---|---|
| Template method | `AgregadoServicoAbstrato` do D5, estendido por todos os serviços (`validarInclusao`, `validarAlteracao`, `validarExclusao`) e pela geração do PDF do certificado | O roteiro da ação é fixo, e cada agregado preenche os passos |
| Strategy | Correção da atividade (automática ou manual, F05), penalidade por atraso (F05), forma de registro da chamada (pelo link ou manual, F11) e extração do histórico por formato de PDF (F03) | Comportamentos que variam e são trocados sem `if` espalhado |
| Observer | Eventos de domínio (resultado do processo, comunicado publicado, certificado aprovado, nova mensagem) publicados para ouvintes, entre eles o notificador de e-mail (EX01) | Quem gera o evento não conhece quem é avisado |
| Proxy | Leitura das avaliações anônimas (F13): um proxy entrega a avaliação sem o autor a quem lê, e só o serviço de domínio vê o autor, para o limite mensal e para o próprio aluno editar, excluir e ver as suas | Protege o anonimato no próprio objeto |
| Decorator | Notificador de e-mail com registro em log e com nova tentativa em caso de falha, empilhados sobre o envio simples (EX01) | Acrescenta comportamento sem mudar o notificador |
| Iterator | Percurso das perguntas do formulário versionado do processo seletivo (F02 e F03) e das questões da atividade (F05) | Percorre a coleção sem expor a estrutura interna |

## 8. Ordem de construção

Cada fase só começa quando a anterior compila e os testes passam. Dentro de cada funcionalidade, o processo segue o `ajudanois/AGENTS.md`: especificar, escrever o `.feature`, modelar no `.cml`, programar o domínio, os testes Cucumber, o banco (DBML), a infraestrutura, o backend e o frontend.

### Fase 0 - Ambiente e base do site
1. JDK 25 e Maven instalados; projeto compilando com `mvn install` e rodando com `mvn spring-boot:test-run -pl ui-backend`, mais o frontend em modo de desenvolvimento.
2. Módulos por subdomínio no lugar de `dominio-ajudanois`, e `.cml` refeitos pela numeração oficial.
3. Layout do site: barra superior, menu lateral por papel, página Início e página da sala com as abas da seção 5. As páginas que ainda não existem mostram "Em construção" com o nome da funcionalidade.
4. Usuários de teste (um coordenador, dois professores e três alunos) carregados ao iniciar.

### Fase 1 - Fundamentos (todos dependem deles)
1. **F09 Usuários**: login com e-mail e senha, papéis e autorização de e-mails.
2. **F10 Matérias.**
3. **F04 Salas**, com participantes, convites e arquivamento.

### Fase 2 - Seleção de monitores
4. **F02 Gerenciar processo seletivo.**
5. **F03 Executar processo seletivo.** O aprovado passa a ser monitor da sala, o que libera as funcionalidades do monitor.

### Fase 3 - Mural
6. **F01 Tipos de postagem.**
7. **F06 Publicação de postagens.**

### Fase 4 - Dia a dia da sala
8. **F05 Atividades.**
9. **F11 Registro de presença.**
10. **F12 Relatório de monitoria.**
11. **F13 Avaliação** (usa o tipo de postagem Avaliação da F01).

### Fase 5 - Comunicação
12. **F07 Canal de comunicação.**
13. **EX01 Notificações por e-mail**, ligadas aos eventos das fases anteriores (Observer e Decorator).

### Fase 6 - Certificados
14. **F08 Certificados de monitoria**, que usa monitoria concluída, presenças e configuração de horas.

### Fase 7 - Entrega
15. Mapa da história do usuário, `.cml` final com o mapa de contextos e conferência dos `.feature` contra as regras.
16. README com como rodar o projeto, declaração de uso de IA a partir do `REGISTRO_IA.md` e revisão final contra a tabela da seção 1.

## 9. Pronto de cada funcionalidade

Uma funcionalidade só é marcada como pronta quando tem:

- [ ] regras do `funcionalidades_oficiais.md` conferidas;
- [ ] cenários `.feature` cobrindo as regras, todos passando no Cucumber;
- [ ] modelo no `.cml` do subdomínio;
- [ ] domínio, infraestrutura e backend seguindo as skills do D5;
- [ ] telas próprias no frontend, acessadas por botões do menu ou da sala;
- [ ] teste manual no navegador com os usuários de teste;
- [ ] linha no `REGISTRO_IA.md` no commit.

## 10. Como rodar

Precisa do JDK 25 e do Maven 3.9 no PATH, e do Node.js para o frontend.

```powershell
mvn -f ajudanois/pom.xml install -pl '!ui-frontend'
```

```powershell
mvn -f ajudanois/pom.xml spring-boot:test-run -pl ui-backend
```

```powershell
npm --prefix ajudanois/ui-frontend/src/main/react start
```

Abra `http://localhost:4200`. Até a F09, os usuários são de teste, todos com a senha `ajudanois`:

| E-mail | Papel |
|---|---|
| coordenacao@ajudanois.edu | Coordenação |
| helena@ajudanois.edu | Professor |
| ricardo@ajudanois.edu | Professor |
| lucas@aluno.edu | Aluno (será monitor) |
| ana@aluno.edu | Aluno |
| bruno@aluno.edu | Aluno |

## 11. Acompanhamento

| Fase | Item | Situação |
|---|---|---|
| 0 | Ambiente (JDK 25, Maven) | feito |
| 0 | Módulos por subdomínio | feito (`.cml` de cada subdomínio refeito junto com a primeira funcionalidade dele) |
| 0 | Layout do site: menu por papel, Início, página da sala com abas e páginas "em construção" | feito |
| 0 | Usuários de teste em memória | feito (substituídos pelo banco na F09) |
| 1 | F09 Gerenciamento de usuários | feito: agregado `Usuario` (identificado pelo `Email`), autorização de e-mails em lote, convite simulado (link na página do usuário), primeiro acesso fora do login, remoção, matérias do professor (códigos em texto até a F10), histórico, busca e filtros; login pelo banco com os usuários de teste carregados ao iniciar |
| 1 | F10 Gerenciamento de matérias | domínio e backend feitos e telas feitos (uso por salas ligado na F04; uso por processos seletivos responde "não" até a F02); teste Vitest e teste no navegador feitos |
| 1 | F04 Gerenciamento de salas | feito: agregado `Sala` (matéria pelo identificador da F10, pessoas pelo `Email`), criação e edição, código de convite com troca, entrada por código e pelo link do QR Code (a imagem do QR Code ainda não é gerada), convite por e-mail simulado com aceitar e recusar, saída e remoção de aluno, arquivar, excluir com restauração em 30 dias e "Excluídas recentemente"; matéria em uso e salas ativas do professor da F10 ligadas às salas; vínculo com processo seletivo responde "não" até a F02; sala de exemplo "Algoritmos · Turma A" carregada ao iniciar; Cucumber, Vitest e teste no navegador como coordenação, professora e aluno feitos |
| 2 | F02 Gerenciar processo seletivo | feito: agregado `ProcessoSeletivo` (matéria da F10 e salas da F04 pelo identificador) com datas, vagas, nota mínima e situação calculada pelo dia; formulário de inscrição versionado, com as perguntas percorridas pelo padrão Iterator; avaliação com respostas e histórico acadêmico, aprovação com alocação do monitor nas salas e lista de espera; cancelar e finalizar publicam os e-mails do EX01; "matéria usada por processo" (F10) e "sala vinculada a processo" (F04) ligados; agregado `Inscricao` criado para a F03, com um processo e duas inscrições de exemplo carregados ao iniciar; Cucumber, Vitest e teste no navegador feitos |
| 2 | F03 inscrição nos processos | feito: `InscricaoServico` com inscrever e cancelar; requisitos conferidos (histórico do semestre, média mínima na matéria, uma inscrição ativa por vez, quem já é monitor da matéria não se inscreve); respostas conferidas pelo Iterator do formulário e versão do formulário conferida no envio; PDF das respostas guardado e aberto pela coordenação e pelo professor; inscrever-se de novo reabre a inscrição cancelada; páginas "Processos abertos", formulário de inscrição e "Minha inscrição"; página do processo aberta ao aluno; inscrições de exemplo passando pela conferência das respostas; sem e-mail, porque as regras não pedem; Cucumber, testes de repositório, Vitest e teste no navegador como aluna e professora feitos |
| 2 | F03 histórico acadêmico | feito: agregado `HistoricoAcademico` (por `Email`) com envio aguardando conferência e envio confirmado; leitura do PDF com o Apache PDFBox e extração por formato com o padrão Strategy (modelo atual e modelo anterior); matrícula conferida com a da F09; vale só no semestre do envio; telas de visualização, envio e conferência; Cucumber, teste da extração com PDF gerado, Vitest e teste no navegador feitos. A inscrição nos processos fica para depois (depende da F02 e da F04) |
| 3 | F01 | feito (tipos do sistema criados ao iniciar; exclusão guarda o tipo como excluído para reservar o nome; contagem de postagens responde 0 até a F06; `.cml` do `sala` ainda não refeito) |
| 3 | F06 | feito (mural com fixados primeiro e filtro por tipo; aula, comunicado, material, extra e personalizados com campos próprios; editar, fixar, excluir e marcar comunicado como lido; e-mail do comunicado pelo EX01; contagem da F01 ligada; atividade, chamada e avaliação reservadas para F05, F11 e F13) |
| 4 | F05 Atividades | feito: agregados `Atividade` (questões de múltipla escolha, caixas de seleção, texto curto, texto longo e envio de PDF, cada uma com pontos; gabarito; prazo e regras de entrega atrasada) e `Entrega` (uma por aluno, sem alterar depois); questões percorridas pelo padrão Iterator e penalidade por atraso pelo padrão Strategy (sem penalidade, desconto por dia ou nota máxima), calculada na leitura pelas regras atuais; correção automática das questões de marcar e manual das escritas e de PDF, com comentário e revisão; edição com travas depois das entregas; exclusão só sem entregas; acompanhamento com filtro por situação, média e acerto por questão; e-mails do EX01 ao publicar e ao revisar a nota; aba "Atividades" da sala e atividades abertas no mural da F06 com a etiqueta do tipo "Atividade" da F01; Cucumber, testes de repositório, Vitest e teste no navegador como professora e aluno feitos |
| 4 | F12 Relatório de monitoria | feito: agregado `RelatorioMonitoria` (sala pelo identificador da F04, monitor pelo `Email`), rascunho só do autor, envio com data e hora, exclusão que apaga o rascunho e deixa o enviado só como "Relatório excluído pelo monitor", leitura pelo professor da sala e pela coordenação com filtros por sala, monitor e situação; página no menu e aba "Relatórios" da sala; o monitor da sala de exemplo (Bruno) vem da aprovação no processo de exemplo da F02; até 3 anexos PDF ou imagem de até 10 MB; Cucumber, testes de repositório, Vitest e teste no navegador feitos |
| 4 | F11 Registro de presença | feito: agregado `Chamada` com a forma de registro pelo padrão Strategy (pelo link ou manual), abertura por monitor, professor ou coordenação (uma por dia), presença pelo link com "Estou presente", marcar e retirar presença à mão, editar o título, encerrar (ou fechar sozinha no tempo limite ou em 24 horas), cancelar, resumo de presença da sala e painel "Minha presença" do aluno; a chamada guarda os alunos da sala na abertura; chamada ligada a uma aula do mural, com "Marcar presença" no cartão da aula; cada chamada no mural da F06 com a etiqueta do tipo "Chamada", a data e a situação; Cucumber, testes de repositório, Vitest e teste no navegador como professora e aluno feitos |
| 4 | F13 Avaliação | feito: agregados `AvaliacaoAvulsa` (só texto, uma por mês em cada sala) e `AvaliacaoPostada` (uma por sala, respostas com 1 a 5 estrelas e texto sobre cada monitor); anonimato pelo padrão Proxy (`AvaliacaoAnonima` mostra "Aluno anônimo" e esconde o autor); aluno edita, exclui e oculta as suas; professor posta e acompanha com a média por monitor; coordenação lê todas; Cucumber, Vitest e teste no navegador feitos. A avaliação postada aparece no mural da F06 ("Avaliar monitor" para o aluno, acompanhamento ou "Postar avaliação" para o professor), e o monitor da sala de exemplo vem da aprovação da F02 |
| 5 | F07 Canal de comunicação | feito: agregados `Conversa` (individual, chat da sala e comentários) e `Mensagem`; conversa individual única por par de pessoas com sala ativa em comum, iniciada pelos avatares da página "Nova conversa"; chat da sala na aba "Chat da sala", criado na primeira visita; enviar com anexo de até 10 MB e prévia de imagem e PDF, responder com trecho, editar zerando as leituras, excluir ("Mensagem apagada"), ocultar pela moderação, confirmação de leitura e contagem de não lidas; sala arquivada deixa os canais somente para leitura; e-mail (EX01) a cada mensagem individual e a cada resposta nos canais da sala. comentários de cada postagem na página da postagem (F06); Cucumber, Vitest e teste no navegador como aluna, aluno e professora feitos |
| 5 | EX01 ligado às funcionalidades | feito: F02, F05, F06, F07 e F08 publicam os eventos de e-mail; F11, F12 e F13 não mandam e-mail, porque a R003 da EX01 não as cita |
| 5 | EX01 base | feito: eventos de domínio (Observer) com `IPublicadorEventos` e `IEventoComEmail`, notificador com log e nova tentativa (Decorator) gravando na caixa de saída simulada, aceite guardado por e-mail com página própria, caixa de saída para a coordenação e e-mail de teste; as funcionalidades ainda não publicam eventos |
| 6 | F08 Certificados de monitoria | feito: agregados `Certificado` (monitor, matéria e salas pelos identificadores da F09, F10 e F04), `Assinatura` e `ConfiguracaoHoras` (únicas no sistema); geração no último dia do semestre (agendada às 23h de 31/07 e 31/12) ou pedida pela coordenação, a partir das aprovações da F02; aval do professor da matéria ou da coordenação com prévia das horas; limite de monitorias com horas; recusa com justificativa, reabertura, reemissão com nova versão e cancelamento; PDF em paisagem com o PDFBox (padrão Template Method); verificação pública pelo código, sem login; e-mails pelo EX01; Cucumber, Vitest e teste no navegador como coordenação, professora e monitor, e sem login, feitos. O certificado de Bruno é gerado na carga dos dados de exemplo, porque 2026.2 ainda não terminou |
| 7 | Entrega | a fazer |
| 7 | Documentação DDD | feito: um `.cml` por subdomínio (F01 a F13 e EX01), [mapa de contextos](ajudanois/docs/mapa-contextos.cml), [mapa da história do usuário](ajudanois/docs/mapa-historias.md) e [linguagem onipresente](ajudanois/docs/linguagem-onipresente.md); validados no Context Mapper. F09, F10 e F01 espelham o código; as demais são projeto e devem ser conferidas quando forem programadas |

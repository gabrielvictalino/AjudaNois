# Guia curto para implementar uma funcionalidade

Resumo do que vale para cada funcionalidade do AjudaNois. Regras completas: `funcionalidades_oficiais.md` (raiz). Ordem e arquitetura: `planejamento_projeto.md` (raiz). Convenções do D5: `ajudanois/AGENTS.md` e as skills em `ajudanois/.agents/skills/desenvolver-*-d5/`. Exemplo de referência: `ajudanois/.agents/d5/exemplo` (agregado Municipio, com ação extra extinguir).

## Ambiente
- No Bash: `export JAVA_HOME="/c/Program Files/Eclipse Adoptium/jdk-25.0.5.10002-hotspot"; export PATH="$JAVA_HOME/bin:$HOME/tools/apache-maven-3.9.11/bin:$PATH"`.
- Compilar e testar o backend: `mvn -B -q install -pl '!ui-frontend'` dentro de `ajudanois/`.
- Frontend: `ui-frontend/src/main/react`, `npm install` uma vez, depois `npx tsc -b` e `npx vitest run`.
- Usuários de teste (senha `ajudanois`): coordenacao@ajudanois.edu, helena@ajudanois.edu e ricardo@ajudanois.edu (professores), lucas@aluno.edu, ana@aluno.edu e bruno@aluno.edu (alunos).

## Backend (padrão D5)
- Pacotes: `br.com.ajudanois.ajudanois.{dominio|aplicacao|infraestrutura|ui.backend}.<subdominio>.<agregado>`, todos com `package-info.java` e `@NullMarked`.
- Domínio no módulo `dominio-<subdominio>`: agregado (`IAgregado`), objetos de valor, `<A>Autorizacoes` quando há ação extra, `<A>Servico` (estende `AgregadoServicoAbstrato`, regras em `validarInclusao`, `validarAlteracao`, `validarInclusaoAlteracao`, `validarExclusao`; ação extra = método que chama `validarAutorizacao`, `validarExistencia` e o método da entidade), `spi/I<A>Repositorio`. Mensagens de erro como constantes públicas do serviço. Papéis: `Autorizacao.COORDENADOR|PROFESSOR|ALUNO`.
- `Email` (em `dominio-compartilhado`) identifica usuários em todo o sistema.
- Testes de domínio: `src/test/resources/features/<agregado>.feature` (`# language: pt`) e `<A>StepDefinitions` com o repositório e o `ISegurancaServico` em mock (Mockito), como `MunicipioStepDefinitions`.
- Infraestrutura: `<A>Jpa`, `I<A>RepositorioJpa`, `<A>Repositorio`, `<A>AplicacaoRepositorio`. Identificador artificial = `Long` com `IDENTITY`.
- Aplicação: `<A>Projecao`, `<A>Consulta`, `<A>Ordenacao`, `<A>AplicacaoServico`, `spi/I<A>AplicacaoRepositorio`.
- Controlador: `@RequestMapping(Backend.PREFIXO + "<subdominio>/<agregado-com-hifen>")`, estende `AgregadoControladorAbstrato`; ação extra = `@PostMapping("{identificador}/<acao>")`.
- Agregado com item no menu: acrescente um atributo com o nome dele em `AutenticacaoRecurso` e receba o serviço dele em `AutenticacaoControlador`, montando com `criarAutorizacoes(Optional.empty())`. No `navegacao.ts`, informe `agregado` no item do menu, que passa a aparecer só com a autorização `buscar`.
- Nada de `@Service`, `@Repository`, `@Component` nem `@Transactional` (o D5 registra e abre a transação).

## Frontend: site real, com cada parte separada
O protótipo HTML serviu só para mostrar o fluxo. O site é um sistema real, bem feito e funcionando, com os componentes do React Bootstrap usados de forma limpa (tabelas, cards, formulários com validação, mensagens de erro). Cada funcionalidade é independente e cada parte dela é uma página separada:
- **Página da funcionalidade** (o caminho que já está no menu, em `src/app/navegacao.ts`): o ponto de entrada, por exemplo a lista com filtros, com botões ou links que levam às outras partes.
- **Página de cada parte** (cadastro, edição, detalhes, ação específica): rota própria com URL própria, aberta por botão ou link. Nada de pop-up ou modal, exceto a confirmação curta de "tem certeza?". Cada página tem um caminho de volta para a página da funcionalidade.
- Rotas declaradas direto em `src/app/rotas.tsx`, dentro de `RotaProtegida` e **antes** de `...paginasPendentes` (assim a página real substitui a "em construção"). Cada rota carrega o componente e o `loader` com `lazy`, e o loader chama `clienteConsultas.ensureQueryData` com o mesmo `queryOptions` que o componente usa. Caminhos no formato `/<subdominio>/<agregado>/<recurso>` ou `/<subdominio>/<agregado>/:id/<recurso>` (por exemplo `/administrativo/materia/:id/alteracao`). A primeira leva ainda usa um `rotas.tsx` por pasta; isso está em [PROXIMOS_PASSOS.md](../../PROXIMOS_PASSOS.md) para corrigir.
- Se precisar de item novo no menu, acrescente em `MENU` de `navegacao.ts` só o item da sua funcionalidade, com o `agregado`.
- Chamadas ao backend com `chamarApi` (`src/d5/api.ts`), consultas com TanStack Query (`queryOptions` e `useSuspenseQuery`), ações com `useMutation`, erros com `publicar('erro', mensagemErro(erro))` de `useNotificacoes`. Formulários com React Hook Form. Um componente por arquivo `.tsx`, com o nome do componente.
- Botões e links de ação aparecem só com a autorização certa: `autorizacoesDe('<agregado>')` para incluir, e as autorizações da instância para alterar, excluir e as ações extras.
- Ações extras (arquivar, aprovar, convidar...) também são especificadas com exemplos no `Fxx.md` da funcionalidade.
- Um teste Vitest simples por funcionalidade (por exemplo, a página da funcionalidade mostra os botões e um botão leva à rota certa).

### Modelo a copiar: F01 (`src/app/tipo-postagem/`)
Antes de escrever o frontend, leia essa pasta inteira e repita o visual e a divisão em páginas, trocando os nomes. Nas rotas, no `useSuspenseQuery` e nas autorizações dos botões, valem as regras acima, mesmo onde a F01 ainda não as segue:
- `api.ts`: tipos do recurso, `queryOptions` de cada consulta e funções das ações (`chamarApi`).
- `<Funcionalidade>.tsx` (página da pesquisa): título `h1.h3` com uma frase de explicação e o botão principal à direita (`Link` com `btn btn-primary`); `Card` com `Nav variant="pills"` para a situação e um formulário de busca; filtros guardados na URL com `useSearchParams`; tabela num componente próprio (`Tabela<X>.tsx`) com os links de cada linha.
- `Inclusao<X>.tsx`, `Alteracao<X>.tsx`, `Detalhes<X>.tsx`, `Exclusao<X>.tsx` e uma página por ação extra: cada uma com o `Voltar` no topo (link "← <Funcionalidade>"), um `Card` e, ao concluir, `navigate` para a pesquisa ou os detalhes com a notificação de sucesso.
- `Formulario<X>.tsx`: um formulário só, usado na inclusão e na alteração, com React Hook Form, `Form.Control.Feedback` para os erros e botões "Salvar" e "Cancelar".
- Situação ou tipo mostrados com `Badge`; datas formatadas em pt-BR; carregamento com `Spinner`; lista vazia com uma frase clara, não uma tabela vazia.
- Ação que muda a situação (desativar, arquivar, aprovar) é botão na página de detalhes ou na linha da tabela, com a confirmação curta antes; exclusão tem a página própria `/:id/exclusao`.
- Textos para a pessoa em português, sem termos técnicos ("Salvar", "Arquivar matéria", nunca "submit" nem "agregado").
- Antes do commit: `npx tsc -b`, `npx vitest run` e o teste no navegador com o usuário de teste do papel certo (`.claude/launch.json` tem "backend" e "frontend").

## Como avisar por e-mail
- Crie um evento que implemente `IEventoComEmail` (`dominio-compartilhado`, pacote `dominio.evento`), com destinatários, assunto, texto e o link do item, e receba `IPublicadorEventos` no construtor do serviço.
- Publique depois da ação: `publicador.publicar(new ComunicadoPublicado(alunos, postagem));`. O `OuvinteEventoEmail` (Observer) envia pelo notificador com log e nova tentativa (Decorator) só a usuários ativos que aceitaram; convites respondem `isExigeAceite() == false`.
- Nos testes Cucumber, use um `IPublicadorEventos` em mock e confira o evento publicado. O e-mail aparece em `/comunicacao/notificacoes/caixa-de-saida` (coordenação).

## Entrega
- Atualize a linha da funcionalidade na seção 11 do `planejamento_projeto.md`.
- Acrescente uma linha no `REGISTRO_IA.md` (raiz) no mesmo commit, no formato das que já estão lá.
- Commits só com o nome do Vagner, sem `Co-Authored-By` nem menção ao Claude.

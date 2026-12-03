# Próximos passos do AjudaNois

Lista do que falta, na ordem em que deve ser feito. O que já está pronto aparece na seção 11 do [planejamento_projeto.md](planejamento_projeto.md). O jeito de programar cada funcionalidade está no [guia de implementação](ajudanois/docs/guia-implementacao.md). As regras do framework ficam em `ajudanois/AGENTS.md` e em `ajudanois/.agents/skills/`.

Cada funcionalidade tem telas próprias no site React. A pesquisa, o cadastro, a edição e as demais operações aplicáveis têm URLs próprias e usam a API do backend. O protótipo HTML serve de referência para esses fluxos.

## Como continuar em outro computador
1. Clone o repositório e instale o JDK 25, o Maven 3.9 e o Node 22.
2. Na pasta `ajudanois/`, rode `mvn -B -q install -pl '!ui-frontend'`. Em `ajudanois/ui-frontend/src/main/react`, rode `npm install`.
3. Para rodar o site, use `mvn spring-boot:test-run -pl ui-backend` (porta 8080) e `npm start` no frontend (porta 4200). Os usuários de teste estão no guia, com a senha `ajudanois`.

## 1. Corrigir o que já foi feito fora das skills (antes da segunda leva)
O código da primeira leva (F09, F10, F04, F01, F03 histórico e EX01 base) funciona, mas não segue as skills em alguns pontos:

- [x] **Especificação por funcionalidade**. F01, F03, F04, F09, F10 e EX01 têm regras e exemplos em `ajudanois/docs/<subdominio>/funcionalidades/`.
- [x] **Banco em DBML**. As 17 tabelas da primeira leva constam nos modelos dos quatro subdomínios com persistência e no [modelo consolidado](ajudanois/docs/projeto.dbml). Os nomes físicos acompanham os mapeamentos JPA existentes, inclusive os prefixos compartilhados pelas tabelas de coleção.
- [x] **EX01 — testes Cucumber**. O [aceite e o envio](ajudanois/dominio-comunicacao/src/test/resources/features/notificacao.feature) cobrem o registro do primeiro aceite, a elegibilidade do destinatário, o conteúdo e o convite antes do aceite. A recusa do primeiro acesso sem aceite está no [cadastro de usuários](ajudanois/dominio-administrativo/src/test/resources/features/usuario.feature).
- [x] **Frontend** (skill desenvolver-frontend). F01, F09, F10, F04, F03 e EX01 têm todas as rotas em `src/app/rotas.tsx`, carregadas com `lazy` e com um loader que chama `clienteConsultas.ensureQueryData`. Os componentes leem com `useSuspenseQuery` e há um componente por arquivo. Os caminhos seguem `/S/A/R` ou `/S/A/:ID/R`: os da F09 passaram a ser `usuario/autorizacao`, `usuario/:id/visualizacao`, `usuario/:id/materias` e `usuario/:id/historico`, e os da EX01 passaram a ser `notificacao/pesquisa`, `notificacao/:id/visualizacao` e `preferencia-notificacao/visualizacao`.
- [x] **Primeiro acesso**. O controlador delega ao `UsuarioAplicacaoServico`, que conclui o cadastro e registra o aceite na mesma transação do pedido.
- [ ] **Conferir os `.cml`** quando cada funcionalidade for programada. Até lá eles são projeto e não espelham o código.

## 2. Segunda leva (funcionalidades que faltam)
Ordem pelas dependências:
- [x] F02 Gerenciar processo seletivo (Iterator nas perguntas do formulário). O que fica para a F03 está no fim do `F02.md`.
- [x] F03 inscrição nos processos (PDF das respostas guardado; aluno vê a página do processo).
- [x] F06 Publicação de postagens (ligar a contagem de postagens da F01).
- [x] F05 Atividades (F11, F12 e F13 já estão prontas). Atividades abertas aparecem no mural da F06; os comentários da F07 ainda não chegam às atividades.
  - [x] F12 Relatório de monitoria (anexos ainda provisórios; o monitor vem da aprovação da F02).
  - [x] F11 Registro de presença.
  - [x] F13 Avaliação (Proxy no anonimato). A avaliação postada aparece no mural da F06.
- [x] F07 Canal de comunicação (comentários das postagens ligados à F06).
- [x] EX01: as funcionalidades publicam os eventos de e-mail. O guia mostra como, na seção "Como avisar por e-mail".
  - [x] F02, F06 e F07 publicam os eventos. F11, F12 e F13 não mandam e-mail, porque a R003 da EX01 só cita F02, F05, F06, F07 e F08.
  - [x] F05 (atividade publicada e nota revisada) e F08 (certificado aprovado, recusado, cancelado e reemitido).
- [x] F08 Certificados de monitoria (o certificado de exemplo do Bruno é gerado ao iniciar, porque 2026.2 ainda não terminou).

Cada uma segue a ordem das skills: especificação, testes, projeto (`.cml`), domínio, banco, infraestrutura, backend e frontend. Depois vêm o teste no navegador e a linha na seção 11 do planejamento.

## 3. Entrega
- [ ] README com como rodar e o que cada integrante fez.
- [ ] Declaração do uso de IA (o [REGISTRO_IA.md](REGISTRO_IA.md) é a base).
- [ ] Revisão final contra a seção 1 do planejamento (o que o professor exige).
- [ ] Decidir com o grupo quem fica com a F12, a F13 e a EX01.
- [ ] Decidir se o e-mail pessoal que ainda aparece no `funcionalidades_oficiais.md` (RN008 da F09) e no protótipo deve ser trocado por um de teste.

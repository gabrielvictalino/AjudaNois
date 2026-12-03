# Próximos passos do AjudaNois

Lista do que falta, na ordem em que deve ser feito. O que já está pronto aparece na seção 11 do [planejamento_projeto.md](planejamento_projeto.md). O jeito de programar cada funcionalidade está no [guia de implementação](ajudanois/docs/guia-implementacao.md). As regras do framework ficam em `ajudanois/AGENTS.md` e em `ajudanois/.agents/skills/`.

## Como continuar em outro computador
1. Clone o repositório e instale o JDK 25, o Maven 3.9 e o Node 22.
2. Na pasta `ajudanois/`, rode `mvn -B -q install -pl '!ui-frontend'`. Em `ajudanois/ui-frontend/src/main/react`, rode `npm install`.
3. Para rodar o site, use `mvn spring-boot:test-run -pl ui-backend` (porta 8080) e `npm start` no frontend (porta 4200). Os usuários de teste estão no guia, com a senha `ajudanois`.

## 1. Corrigir o que já foi feito fora das skills (antes da segunda leva)
O código da primeira leva (F09, F10, F04, F01, F03 histórico e EX01 base) funciona, mas não segue as skills em alguns pontos:

- [ ] **Especificação por funcionalidade** (skill especificar-funcionalidade): criar `ajudanois/docs/<subdominio>/funcionalidades/Fxx.md` para cada funcionalidade feita, com as regras e os exemplos das operações. As ações extras (arquivar, desativar, convidar, conferir etc.) também precisam de exemplos.
- [ ] **Banco em DBML** (skill projetar-banco): criar `docs/<subdominio>/projeto.dbml` e `docs/projeto.dbml`, com os nomes em maiúsculas e o prefixo de 3 letras que já está nas tabelas (`MAT_`, `SAL_`, `HAC_`...).
- [ ] **EX01 sem `.feature`**: escrever o Cucumber do aceite e do envio de notificações.
- [ ] **Frontend** (skill desenvolver-frontend), em F01, F09, F10, F04, F03 e EX01:
  - todas as rotas declaradas em `src/app/rotas.tsx`, cada uma com `lazy` para o componente e um `loader` que chama `clienteConsultas.ensureQueryData`. Hoje cada pasta tem o seu `rotas.tsx`;
  - componentes lendo com `useSuspenseQuery`, e não com `useQuery`;
  - um componente por arquivo: separar o `materia/PaginasMateria.tsx` em `InclusaoMateria.tsx`, `AlteracaoMateria.tsx` e `ExclusaoMateria.tsx`;
  - caminhos no formato `/S/A/R` ou `/S/A/:ID/R`: na F09, `usuario/ver/:email` passa a ser `usuario/:id/visualizacao`;
  - botões e links de ação mostrados só com a autorização certa (`autorizacoesDe`, ou as autorizações da instância).
- [ ] **Primeiro acesso**: o `PrimeiroAcessoControlador` chama dois serviços de domínio (usuário e aceite de e-mail). Essa orquestração deve ir para um serviço de aplicação.
- [ ] **Conferir os `.cml`** quando cada funcionalidade for programada. Até lá eles são projeto e não espelham o código.

## 2. Segunda leva (funcionalidades que faltam)
Ordem pelas dependências:
- [ ] F02 Gerenciar processo seletivo (Iterator nos candidatos).
- [ ] F03 inscrição nos processos (depende da F02 e da F04).
- [ ] F06 Publicação de postagens (ligar a contagem de postagens da F01).
- [ ] F05 Atividades, F11 Registro de presença, F12 Relatório de monitoria e F13 Avaliação (Proxy no anonimato).
- [ ] F07 Canal de comunicação.
- [ ] EX01: fazer as funcionalidades publicarem os eventos de e-mail. O guia mostra como, na seção "Como avisar por e-mail".
- [ ] F08 Certificados de monitoria.

Cada uma segue a ordem das skills: especificação, testes, projeto (`.cml`), domínio, banco, infraestrutura, backend e frontend. Depois vêm o teste no navegador e a linha na seção 11 do planejamento.

## 3. Entrega
- [ ] README com como rodar e o que cada integrante fez.
- [ ] Declaração do uso de IA (o [REGISTRO_IA.md](REGISTRO_IA.md) é a base).
- [ ] Revisão final contra a seção 1 do planejamento (o que o professor exige).
- [ ] Decidir com o grupo quem fica com a F12, a F13 e a EX01.
- [ ] Decidir se o e-mail pessoal que ainda aparece no `funcionalidades_oficiais.md` (RN008 da F09) e no protótipo deve ser trocado por um de teste.

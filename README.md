# AjudaNois
Sistema de monitoria acadêmica, feito com DDD (Domain-Driven Design) sobre o framework [D5](https://d5.sauloaraujo.dev).

O código fica na pasta `ajudanois/`. A documentação completa (arquitetura, padrões e onde cada exigência do trabalho está no código) está no [DOCUMENTACAO.md](DOCUMENTACAO.md). O mapa da história de usuários está neste link: [Mapa de histórias do usuário]( https://excalidraw.com/#json=CxLz1Il55N4W2Kx40HrP9,cXw1l72t1FPGKaSrOKSWCw )

## Site oficial
O AjudaNois está no ar em [ajudanois.onrender.com](https://ajudanois.onrender.com). O primeiro acesso pode demorar cerca de um minuto, enquanto o servidor acorda.

Usuários de teste (a senha de todos é `senha`):

| Papel | E-mail |
|---|---|
| Coordenação | coord@email.com |
| Professor | prof@email.com |
| Aluno | aluno@email.com |
| Monitor | monitor@email.com |

## Divisão das funcionalidades
Este projeto tem a seguinte divisão de funcionalidades:

| Integrante | Funcionalidade | Dificuldade |
|---|---|---|
| Júlia | [F11 - Registro de presença](ajudanois/docs/sala/funcionalidades/F11.md) | Média |
| Júlia | [F12 - Relatório de monitoria](ajudanois/docs/sala/funcionalidades/F12.md) | Fácil |
| Júlia | [F13 - Avaliação](ajudanois/docs/sala/funcionalidades/F13.md) | Fácil |
| David | [F05 - Gerenciamento de atividades](ajudanois/docs/sala/funcionalidades/F05.md) | Difícil |
| David | [F07 - Canal de comunicação](ajudanois/docs/comunicacao/funcionalidades/F07.md) | Difícil |
| Aline | [F01 - Gerenciamento de postagens](ajudanois/docs/sala/funcionalidades/F01.md) | Fácil |
| Aline | [F06 - Publicação de postagens](ajudanois/docs/sala/funcionalidades/F06.md) | Média |
| Aline | [F08 - Certificados de monitoria](ajudanois/docs/certificacao/funcionalidades/F08.md) | Média |
| Gabriel | [F04 - Gerenciamento de salas](ajudanois/docs/administrativo/funcionalidades/F04.md) | Média |
| Gabriel | [F09 - Gerenciamento de usuários](ajudanois/docs/administrativo/funcionalidades/F09.md) | Fácil |
| Gabriel | [F10 - Gerenciamento de matérias](ajudanois/docs/administrativo/funcionalidades/F10.md) | Média |
| Vagner | [F02 - Gerenciar processo seletivo](ajudanois/docs/selecao/funcionalidades/F02.md) | Difícil |
| Vagner | [F03 - Executar processo seletivo](ajudanois/docs/selecao/funcionalidades/F03.md) | Difícil |

Cada integrante tem também um documento no Google Docs com as suas funcionalidades:

- [Funcionalidades de Júlia](https://docs.google.com/document/d/1xUWMTE3htY1swRY1IA84uhsd_61exqfCkkgY7hkWTA8/edit)
- [Funcionalidades de David](https://docs.google.com/document/d/1NC3s84eIBa3rohXGs_kGMX4QddHu5TwSZxwv1MuVTRA/edit)
- [Funcionalidades de Aline](https://docs.google.com/document/d/1_Qv2Rwlhsh3H_WWKaGDGarkN6-cVPvEJ0BnUMYFfD_M/edit)
- [Funcionalidades de Gabriel](https://docs.google.com/document/d/1miRd_vHkFsrlfCmbBguDax3qtit-kiNQOi5Rd3wgp-A/edit)
- [Funcionalidades de Vagner](https://docs.google.com/document/d/1oZklMSFHHlq2Z5ExToHpcqqoXFEA1yV5ZhkohNNyn3k/edit)

Cada funcionalidade está descrita na pasta `funcionalidades` do seu subdomínio, dentro de `ajudanois/docs/` (os links da tabela levam a elas). As regras de negócio de todas estão reunidas no [funcionalidades_oficiais.md](funcionalidades_oficiais.md).

## Padrões de projeto
Cada integrante usa um padrão de projeto numa funcionalidade sua:

| Integrante | Padrão | Funcionalidade |
|---|---|---|
| Júlia | Proxy | F13 - Avaliação (anonimato de quem avaliou) |
| David | Strategy | F05 - Gerenciamento de atividades (penalidade por atraso) |
| Aline | Template method | F08 - Certificados de monitoria (PDF do certificado) |
| Gabriel | Observer | F09 - Gerenciamento de usuários (convite de acesso por e-mail) |
| Vagner | Iterator | F02 - Gerenciar processo seletivo (perguntas do formulário) |

Os arquivos de cada padrão estão na [seção 5 do DOCUMENTACAO.md](DOCUMENTACAO.md#5-padrões-de-projeto).

## E-mail e senha da coordenação
Para o projeto funcionar, por enquanto o e-mail que envia as mensagens do sistema e a senha dele têm que ser definidos manualmente. Isso ainda vai ser ajustado.

Na pasta `ajudanois`, crie o arquivo `.env` a partir do modelo [ajudanois/.env.example](ajudanois/.env.example) e coloque nele o seu e-mail do Gmail e uma senha de app criada para ele (em myaccount.google.com/apppasswords, que exige a verificação em duas etapas):

```
AJUDANOIS_EMAIL_USUARIO=seu-endereco@gmail.com
AJUDANOIS_EMAIL_SENHA=a senha de app de 16 letras, sem espaços
```

O `.env` fica só no seu computador: o `.gitignore` impede que ele vá para o GitHub, porque o repositório é público e a senha daria acesso à conta. Sem ele o sistema funciona, mas nenhum e-mail sai, e o log do backend avisa.

## Testando os e-mails enviados
Ao adicionar um usuário ou convidar alguém para uma sala, o sistema manda um e-mail para o endereço informado. Para testar, é recomendado usar o [Mailinator](https://www.mailinator.com): cadastre um endereço como `teste123@mailinator.com` e, no site do Mailinator, digite `teste123` na caixa pública para ler a mensagem enviada.
Também dá para usar o seu próprio e-mail. Como o banco de dados é local (fica no seu computador, em `~/ajudanois-dados`), os usuários que você cria não aparecem para mais ninguém.

## Como rodar
A máquina precisa ter:

- JDK 25
- Maven 3.9
- NodeJS 22 ou mais recente, com o NPM

Abra dois terminais, um para o backend e outro para o frontend, e rode os comandos na sequência.

**Terminal 1, backend** (a partir da pasta do repositório):

```powershell
cd ajudanois
mvn clean install
mvn spring-boot:test-run -pl ui-backend
```

O `mvn clean install` só é preciso na primeira vez e depois de atualizar o código. Ele não pode rodar com o backend aberto: pare o backend antes (Ctrl+C).

**Terminal 2, frontend** (a partir da pasta do repositório):

```powershell
cd ajudanois/ui-frontend/src/main/react
npm install
npm start
```

O `npm install` só é preciso na primeira vez.

Com os dois rodando, acesse http://localhost:4200.

## Usuários e matérias iniciais
Ao subir o backend pela primeira vez, ele cadastra os usuários iniciais (F09, RN008), já ativos, e as 45 matérias da grade de Ciência da Computação (F10), todas lecionadas pelo professor inicial:

| Papel | E-mail | Senha |
|---|---|---|
| Coordenador | coord@email.com | senha |
| Professor | prof@email.com | senha |
| Aluno (matrícula 2024300050) | aluno@email.com | senha |
| Monitor (aluno, matrícula 2024200051) | monitor@email.com | senha |

O coordenador, o professor e o aluno são os três usuários iniciais da F09. O monitor vem dos dados de teste e não é criado quando o backend sobe com `AJUDANOIS_DADOS_TESTE=false`.

Pela tela de usuários, o coordenador adiciona os professores e os alunos, e cada um recebe o próprio convite por e-mail.

## Dados de teste
Junto com os usuários iniciais, o backend cria dados de teste para cada funcionalidade já ter algo para experimentar:

| O quê | Onde testar |
|---|---|
| Sala "Fundamentos de programação · Turma A", do professor, com o aluno e o monitor | F04, F06, F07 |
| Sala "Algoritmos e estrutura de dados · Turma A", do professor | F04 |
| Processo seletivo de Fundamentos de programação, já finalizado, em que o monitor foi aprovado e alocado na sala | F02 |
| Processo seletivo de Algoritmos e estrutura de dados, com inscrições abertas por 30 dias | F02, F03 (entre como aluno) |
| Atividade "Lista 1: variáveis e condicionais", com prazo de 7 dias | F05 |
| Chamada "Monitoria de hoje", aberta pelo monitor | F11 |
| Avaliação do monitor postada pelo professor | F13 |
| Certificado do monitor aguardando aval | F08 (entre como coordenador para dar o aval) |

Os dados de teste são criados só uma vez, com o banco vazio. Para começar do zero, pare o backend e apague a pasta `~/ajudanois-dados`. Para subir sem eles, defina `AJUDANOIS_DADOS_TESTE=false` no `.env`.

# AjudaNois
Sistema de monitoria acadêmica, feito com DDD (Domain-Driven Design) sobre o framework [D5](https://d5.sauloaraujo.dev).

O código fica na pasta `ajudanois/`. As regras de cada funcionalidade estão no `funcionalidades_oficiais.md`, e a documentação do projeto (funcionalidades, arquitetura, padrões e onde cada exigência do trabalho está no código), no [DOCUMENTACAO.md](DOCUMENTACAO.md).

## Build
Para efetuar o build do projeto, execute dentro da pasta `ajudanois/` o comando:

`mvn clean install`

A máquina onde o build será executado precisa conter:

- JDK 25
- Maven 3.9
- NodeJS 22 ou mais recente, com o NPM

## Execução
Após realizar o build, execute o backend dentro da pasta `ajudanois/`:

`mvn spring-boot:test-run -pl ui-backend`

Em outro terminal, execute o frontend dentro da pasta `ajudanois/ui-frontend/src/main/react` (o `npm install` só é preciso na primeira vez):

`npm install`

`npm start`

Para acessar o sistema, visite o endereço http://localhost:4200. O banco é o H2, guardado no arquivo `~/ajudanois-dados/ajudanois.mv.db` (fora do repositório), então os dados continuam depois de reiniciar o backend. Outro caminho pode ser usado com `AJUDANOIS_BANCO`.

## Usuários e matérias iniciais
Ao subir o backend pela primeira vez, ele cadastra os usuários iniciais (F09, RN008), já ativos, e as 45 matérias da grade de Ciência da Computação (F10), todas lecionadas pelo professor inicial:

| Papel | E-mail | Senha |
|---|---|---|
| Coordenador | coord@email.com | senha |
| Professor | prof@email.com | senha |
| Aluno (matrícula 2024200050) | aluno@email.com | senha |

O endereço coord@email.com não existe. Os e-mails enviados a ele vão para a caixa real de quem coordena, que fica numa variável de ambiente para o e-mail pessoal não ir para o repositório público. No terminal do backend, antes do `mvn spring-boot:test-run`:

```powershell
$env:AJUDANOIS_COORDENADOR = "endereco-do-coordenador@gmail.com"
```

Pela tela de usuários, o coordenador adiciona os professores e os alunos, e cada um recebe o próprio convite por e-mail.

## E-mails de verdade
Os e-mails do sistema são os convites de acesso (F09) e de sala (F04) e os avisos do processo seletivo (F02) e dos certificados (F08). Sem configuração, nenhum deles sai, e o log do backend avisa. Para eles chegarem pelo Gmail, crie uma senha de app na conta Google que vai enviar (myaccount.google.com/apppasswords, que exige a verificação em duas etapas) e, no terminal do backend, antes do `mvn spring-boot:test-run`:

```powershell
$env:AJUDANOIS_EMAIL_USUARIO = "seu-endereco@gmail.com"
$env:AJUDANOIS_EMAIL_SENHA = "a senha de app de 16 letras"
```

Outro servidor SMTP pode ser usado com `AJUDANOIS_EMAIL_SERVIDOR` e `AJUDANOIS_EMAIL_PORTA`.

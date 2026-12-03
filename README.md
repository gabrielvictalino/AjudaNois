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

Para acessar o sistema, visite o endereço http://localhost:4200. O banco é o H2 em memória, carregado com dados de exemplo a cada execução.

Usuários de exemplo, todos com a senha `ajudanois`:

| Papel | E-mail |
|---|---|
| Coordenação | coordenacao@ajudanois.edu |
| Professores | helena@ajudanois.edu, ricardo@ajudanois.edu |
| Alunos | lucas@aluno.edu, ana@aluno.edu, bruno@aluno.edu (monitor da sala de exemplo) |

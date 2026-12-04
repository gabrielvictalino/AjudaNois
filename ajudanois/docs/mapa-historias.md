# Mapa da história do usuário

Mapa do AjudaNois, montado a partir do [funcionalidades_oficiais.md](../../funcionalidades_oficiais.md). Os termos usados estão na [linguagem onipresente](linguagem-onipresente.md).

- **Atividades (backbone):** o que a pessoa faz no sistema, da esquerda para a direita, na ordem em que acontece ao longo do semestre.
- **Tarefas:** os passos de cada atividade, de cima para baixo.
- **Histórias:** o detalhe de cada tarefa, com o papel e a funcionalidade.

## Papéis

| Papel | Quem é |
|---|---|
| Coordenação | Usuário com o papel de coordenador. Faz também tudo o que o professor faz, em todas as matérias |
| Professor | Usuário que leciona matérias |
| Monitor | Aluno aprovado num processo seletivo e alocado numa sala. Não é um papel de login |
| Aluno | Usuário que participa das salas e se inscreve nos processos seletivos |
| Qualquer pessoa | Sem login, só para verificar um certificado |

## Mapa (atividades e tarefas)

| 1. Entrar na plataforma | 2. Preparar o semestre | 3. Escolher monitores | 4. Participar da sala | 5. Publicar e estudar | 6. Registrar presença | 7. Conversar | 8. Acompanhar a monitoria | 9. Certificar |
|---|---|---|---|---|---|---|---|---|
| Adicionar usuário (F09) | Cadastrar matérias (F10) | Criar processo seletivo (F02) | Convidar alunos (F04) | Publicar no mural (F06) | Abrir chamada (F11) | Conversar em particular (F07) | Escrever relatório (F12) | Configurar assinatura e horas (F08) |
| Fazer o primeiro acesso (F09) | Definir professores (F10, F09) | Montar formulário (F02) | Entrar por código ou QR Code (F04) | Publicar atividade (F05) | Marcar presença pelo link (F11) | Comentar postagens (F07) | Ler relatórios (F12) | Gerar certificados (F08) |
| Entrar com e-mail e senha (requisito) | Criar salas (F04) | Enviar histórico (F03) | Responder convite (F04) | Entregar atividade (F05) | Marcar presença manual (F11) | Usar o chat da sala (F07) | Avaliar o monitor (F13) | Dar o aval (F08) |
| Gerenciar usuários (F09) | Cadastrar tipos de postagem (F01) | Inscrever-se (F03) | Sair ou remover alunos (F04) | Corrigir e ver a nota (F05) | Acompanhar frequência (F11) | Moderar mensagens (F07) | Postar e responder avaliação (F13) | Baixar o certificado (F08) |
| | Arquivar e excluir (F10, F04) | Avaliar, alocar e finalizar (F02) | | Ler o mural e comunicados (F06) | | Receber e-mails (F02, F08) | Ver avaliações anônimas (F13) | Verificar autenticidade (F08) |

## Diagrama

```mermaid
flowchart LR
    subgraph A1["1. Entrar na plataforma"]
        direction TB
        a11["Adicionar usuário<br/>Coordenação · F09"] ~~~ a12["Fazer o primeiro acesso<br/>Todos · F09"] ~~~ a13["Entrar com e-mail e senha<br/>Todos · requisito"] ~~~ a14["Gerenciar usuários<br/>Coordenação · F09"]
    end
    subgraph A2["2. Preparar o semestre"]
        direction TB
        a21["Cadastrar matérias e professores<br/>Coordenação · F10"] ~~~ a22["Criar salas<br/>Professor · F04"] ~~~ a23["Cadastrar tipos de postagem<br/>Coordenação · F01"] ~~~ a24["Arquivar e excluir<br/>Coordenação, Professor · F10, F04"]
    end
    subgraph A3["3. Escolher monitores"]
        direction TB
        a31["Criar processo e formulário<br/>Professor · F02"] ~~~ a32["Enviar histórico<br/>Aluno · F03"] ~~~ a33["Inscrever-se<br/>Aluno · F03"] ~~~ a34["Avaliar, alocar e finalizar<br/>Professor · F02"]
    end
    subgraph A4["4. Participar da sala"]
        direction TB
        a41["Convidar alunos<br/>Professor · F04"] ~~~ a42["Entrar por convite, código ou QR Code<br/>Aluno · F04"] ~~~ a43["Sair ou remover<br/>Aluno, Professor · F04"]
    end
    subgraph A5["5. Publicar e estudar"]
        direction TB
        a51["Publicar no mural<br/>Professor, Monitor · F06"] ~~~ a52["Ler o mural e comunicados<br/>Aluno · F06"] ~~~ a53["Publicar e corrigir atividade<br/>Professor, Monitor · F05"] ~~~ a54["Entregar e ver a nota<br/>Aluno · F05"]
    end
    subgraph A6["6. Registrar presença"]
        direction TB
        a61["Abrir e encerrar chamada<br/>Monitor, Professor · F11"] ~~~ a62["Marcar presença pelo link<br/>Aluno · F11"] ~~~ a63["Marcar presença manual<br/>Monitor, Professor · F11"] ~~~ a64["Acompanhar frequência<br/>Aluno, Monitor, Professor · F11"]
    end
    subgraph A7["7. Conversar"]
        direction TB
        a71["Conversar, comentar e usar o chat<br/>Todos · F07"] ~~~ a72["Moderar mensagens<br/>Professor, Coordenação · F07"] ~~~ a73["Receber e-mails<br/>Todos · F02, F08"]
    end
    subgraph A8["8. Acompanhar a monitoria"]
        direction TB
        a81["Escrever relatório<br/>Monitor · F12"] ~~~ a82["Ler relatórios<br/>Professor, Coordenação · F12"] ~~~ a83["Postar avaliação<br/>Professor · F13"] ~~~ a84["Avaliar o monitor<br/>Aluno · F13"]
    end
    subgraph A9["9. Certificar"]
        direction TB
        a91["Configurar assinatura e horas<br/>Coordenação · F08"] ~~~ a92["Dar o aval<br/>Professor, Coordenação · F08"] ~~~ a93["Baixar o certificado<br/>Monitor · F08"] ~~~ a94["Verificar autenticidade<br/>Qualquer pessoa · F08"]
    end
    A1 --> A2 --> A3 --> A4 --> A5 --> A6 --> A7 --> A8 --> A9
```

## Histórias por funcionalidade

### 1. Entrar na plataforma

| História | Funcionalidade | Papel | Como…, quero…, para… |
|---|---|---|---|
| H01 | F09 | Coordenação | Como coordenação, quero adicionar um usuário com e-mail, papel, nome completo e matrícula e enviar o convite, para que só entre quem eu liberar |
| H02 | F09 | Coordenação | Como coordenação, quero reenviar ou cancelar um convite pendente, para resolver quem não conseguiu entrar |
| H03 | F09 | Aluno, Professor | Como pessoa convidada, quero só criar a minha senha pelo link do convite, para ativar minha conta |
| H04 | Requisito | Todos | Como usuário, quero entrar com e-mail e senha, para acessar o que é meu (requisito do sistema, fora da F09) |
| H05 | F09 | Coordenação | Como coordenação, quero buscar, filtrar e remover usuários mantendo o histórico, para controlar o acesso |

### 2. Preparar o semestre

| História | Funcionalidade | Papel | Como…, quero…, para… |
|---|---|---|---|
| H06 | F10 | Coordenação | Como coordenação, quero cadastrar e editar matérias com pelo menos um professor, para usá-las nas salas e seleções |
| H07 | F09, F10 | Coordenação | Como coordenação, quero definir as matérias que cada professor leciona, para que ele só gerencie as dele |
| H08 | F10 | Coordenação | Como coordenação, quero arquivar, desarquivar e excluir matérias, para manter só o que é oferecido |
| H09 | F04 | Professor | Como professor, quero criar e editar salas das minhas matérias com o máximo de monitores, para organizar a monitoria |
| H10 | F04 | Professor | Como professor, quero arquivar e desarquivar uma sala, para encerrar o uso sem perder o conteúdo |
| H11 | F04 | Coordenação | Como coordenação, quero excluir uma sala e restaurá-la em até 30 dias, para corrigir enganos |
| H12 | F01 | Coordenação | Como coordenação, quero cadastrar, desativar e excluir tipos de postagem com nome e cor, para o mural ficar fácil de ler |

### 3. Escolher monitores

| História | Funcionalidade | Papel | Como…, quero…, para… |
|---|---|---|---|
| H13 | F02 | Professor | Como professor, quero criar um processo seletivo com datas, vagas, salas e nota mínima, para abrir a seleção |
| H14 | F02 | Professor | Como professor, quero montar o formulário de inscrição, para saber o que preciso de cada candidato |
| H15 | F02 | Professor | Como professor, quero cancelar ou excluir um processo, para desfazer uma seleção que não vai acontecer |
| H16 | F03 | Aluno | Como aluno, quero enviar o PDF do histórico e conferir as disciplinas extraídas, para poder me inscrever |
| H17 | F03 | Aluno | Como aluno, quero ver os processos abertos e me inscrever respondendo ao formulário, para concorrer a monitor |
| H18 | F03 | Aluno | Como aluno, quero acompanhar e cancelar minha inscrição, para saber em que situação estou |
| H19 | F02 | Professor | Como professor, quero avaliar os candidatos vendo respostas e histórico e alocar os aprovados nas salas, para formar a equipe |
| H20 | F02 | Professor | Como professor, quero consultar a lista de espera e finalizar o processo, para que todos recebam o resultado |

### 4. Participar da sala

| História | Funcionalidade | Papel | Como…, quero…, para… |
|---|---|---|---|
| H21 | F04 | Professor | Como professor, quero convidar alunos por e-mail e gerar o código e o QR Code, para a turma entrar |
| H22 | F04 | Aluno | Como aluno, quero entrar pelo código ou QR Code e aceitar ou recusar convites, para participar da sala |
| H23 | F04 | Aluno, Professor | Como aluno, quero sair da sala, e como professor, remover um aluno, para manter a lista correta |

### 5. Publicar e estudar

| História | Funcionalidade | Papel | Como…, quero…, para… |
|---|---|---|---|
| H24 | F06 | Professor, Monitor, Coordenação | Como equipe da sala, quero publicar aulas, comunicados, materiais e outras postagens, para informar a turma |
| H25 | F06 | Professor, Monitor | Como autor, quero editar, fixar e excluir postagens, para manter o mural em dia |
| H26 | F06 | Aluno | Como aluno, quero ver e filtrar o mural e marcar comunicados como lidos, para não perder avisos |
| H27 | F05 | Professor, Monitor | Como equipe da sala, quero publicar atividades com questões, pontos, prazo e regras de atraso, para a turma praticar |
| H28 | F05 | Aluno | Como aluno, quero entregar a atividade e ver minha nota e os comentários, para saber como fui |
| H29 | F05 | Professor, Monitor | Como equipe da sala, quero corrigir, revisar e acompanhar as entregas, para dar a nota e ver as dificuldades |

### 6. Registrar presença

| História | Funcionalidade | Papel | Como…, quero…, para… |
|---|---|---|---|
| H30 | F11 | Monitor, Professor | Como equipe da sala, quero abrir, encerrar e cancelar a chamada pelo link ou manual, para registrar quem veio |
| H31 | F11 | Aluno | Como aluno, quero marcar presença pelo link com a minha conta, para ter a presença registrada |
| H32 | F11 | Monitor, Professor | Como equipe da sala, quero marcar ou retirar presenças manualmente, para corrigir a chamada |
| H33 | F11 | Aluno, Monitor, Professor | Como participante, quero ver o painel e o percentual de presença, para acompanhar a frequência |

### 7. Conversar

| História | Funcionalidade | Papel | Como…, quero…, para… |
|---|---|---|---|
| H34 | F07 | Todos | Como participante, quero conversar em particular com alguém de uma sala minha, para tirar dúvidas |
| H35 | F07 | Todos | Como participante, quero comentar postagens e usar o chat da sala, para conversar com a turma |
| H36 | F07 | Todos | Como autor, quero responder, editar, apagar e ver quem leu, para controlar minhas mensagens |
| H37 | F07 | Professor, Coordenação | Como professor, quero ocultar mensagens dos comentários e do chat, para moderar a sala |
| H38 | F02, F08 | Todos | Como usuário, quero receber um e-mail com o link quando um processo seletivo ou um certificado me envolve, para não precisar ficar conferindo o sistema |

### 8. Acompanhar a monitoria

| História | Funcionalidade | Papel | Como…, quero…, para… |
|---|---|---|---|
| H39 | F12 | Monitor | Como monitor, quero salvar rascunhos, enviar e excluir relatórios, para contar como vai a monitoria |
| H40 | F12 | Professor, Coordenação | Como professor, quero ler os relatórios das minhas salas, para acompanhar o monitor |
| H41 | F13 | Professor | Como professor, quero postar uma avaliação do monitor com prazo, para ouvir a turma |
| H42 | F13 | Aluno | Como aluno, quero avaliar o monitor de forma anônima, avulsa ou respondendo à avaliação postada, para dar minha opinião |
| H43 | F13 | Aluno | Como aluno, quero ver, editar, excluir e ocultar minhas avaliações, para controlar o que enviei |
| H44 | F13 | Professor, Coordenação | Como professor, quero ler as avaliações e a média de estrelas sem saber quem escreveu, para melhorar a monitoria |

### 9. Certificar

| História | Funcionalidade | Papel | Como…, quero…, para… |
|---|---|---|---|
| H45 | F08 | Coordenação | Como coordenação, quero cadastrar a assinatura e configurar as horas, para que os certificados saiam corretos |
| H46 | F08 | Professor, Coordenação | Como professor, quero aprovar, recusar e reabrir certificados, para confirmar a monitoria concluída |
| H47 | F08 | Coordenação | Como coordenação, quero reemitir ou cancelar um certificado, para corrigir uma emissão |
| H48 | F08 | Monitor | Como monitor, quero acompanhar, visualizar e baixar meus certificados, para comprovar as horas |
| H49 | F08 | Qualquer pessoa | Como qualquer pessoa, quero verificar um certificado pelo código, para saber se é autêntico |

## Fatias de entrega

As funcionalidades e quem responde por cada uma estão na seção 1 da [documentação](../../DOCUMENTACAO.md).

| Entrega | Funcionalidades | Histórias |
|---|---|---|
| 1. Fundamentos | F09, F10, F04 | H01 a H11, H21 a H23 |
| 2. Seleção de monitores | F02, F03 | H13 a H20 |
| 3. Mural | F01, F06 | H12, H24 a H26 |
| 4. Dia a dia da sala | F05, F11, F12, F13 | H27 a H33, H39 a H44 |
| 5. Comunicação | F07, e-mails da F02 e da F08 | H34 a H38 |
| 6. Certificados | F08 | H45 a H49 |

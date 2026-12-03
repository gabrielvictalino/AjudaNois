# language: pt
Funcionalidade: Assinatura e horas dos certificados
  Para que os certificados saiam assinados e com as horas certas
  Como coordenação
  Quero cadastrar a assinatura e definir as horas complementares de cada monitoria

  # RN003
  Cenário: A coordenação altera a configuração de horas
    Dado que a configuração atual é de 10 horas a até 2 monitorias
    E que estou logado como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu altero a configuração para 15 horas a até 3 monitorias
    Então a alteração das configurações é concluída
    E a configuração atual é de 15 horas a até 3 monitorias

  Esquema do Cenário: As horas e o limite são inteiros maiores que zero
    Dado que a configuração atual é de 10 horas a até 2 monitorias
    E que estou logado como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu altero a configuração para <horas> horas a até <monitorias> monitorias
    Então a alteração das configurações é recusada com a mensagem "<mensagem>"

    Exemplos:
      | horas | monitorias | mensagem                                                                       |
      | 0     | 2          | As horas por monitoria devem ser um número inteiro maior que zero              |
      | 10    | 0          | O número de monitorias que rendem horas deve ser um número inteiro maior que zero |

  Cenário: O professor não altera a configuração de horas
    Dado que a configuração atual é de 10 horas a até 2 monitorias
    E que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu altero a configuração para 15 horas a até 3 monitorias
    Então a alteração das configurações é recusada por falta de autorização

  # RN001
  Cenário: A coordenação cadastra a assinatura com imagem
    Dado que estou logado como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu cadastro a assinatura de "Marina Oliveira", "Coordenadora de monitorias", com uma imagem PNG de 120 KB
    Então a alteração das configurações é concluída
    E a assinatura atual é de "Marina Oliveira" com imagem

  Cenário: Existe uma única assinatura
    Dado que a assinatura de "Marina Oliveira", "Coordenadora de monitorias" está cadastrada com imagem
    E que estou logado como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu cadastro a assinatura de "Paulo Souza", "Diretor", sem imagem
    Então a alteração das configurações é recusada com a mensagem "Já existe uma assinatura cadastrada: altere ou exclua a atual"

  Esquema do Cenário: A imagem é PNG ou JPG de até 500 KB
    Dado que estou logado como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu cadastro a assinatura de "Marina Oliveira", "Coordenadora de monitorias", com uma imagem <tipo> de <tamanho> KB
    Então a alteração das configurações é recusada com a mensagem "A imagem da assinatura deve ser PNG ou JPG de até 500 KB"

    Exemplos:
      | tipo | tamanho |
      | GIF  | 50      |
      | PNG  | 600     |

  # RN002
  Cenário: A coordenação remove só a imagem
    Dado que a assinatura de "Marina Oliveira", "Coordenadora de monitorias" está cadastrada com imagem
    E que estou logado como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu removo a imagem da assinatura
    Então a alteração das configurações é concluída
    E a assinatura atual é de "Marina Oliveira" sem imagem

  Cenário: A cópia da assinatura no certificado não muda quando ela é excluída
    Dado que a assinatura de "Marina Oliveira", "Coordenadora de monitorias" está cadastrada com imagem
    E que um certificado guardou a cópia da assinatura atual
    E que estou logado como "coordenacao@ajudanois.edu" com o papel "COORDENADOR"
    Quando eu excluo a assinatura
    Então a alteração das configurações é concluída
    E não há assinatura cadastrada
    E a cópia guardada no certificado continua de "Marina Oliveira" com imagem

  Cenário: O professor não cadastra a assinatura
    Dado que estou logado como "helena@ajudanois.edu" com o papel "PROFESSOR"
    Quando eu cadastro a assinatura de "Helena Martins", "Professora", sem imagem
    Então a alteração das configurações é recusada por falta de autorização

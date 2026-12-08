# language: pt
Funcionalidade: Certificados de monitoria
  Para comprovar as monitorias e ganhar horas complementares
  Como monitor
  Quero receber um certificado de cada monitoria, com o aval da coordenação,
  e que qualquer pessoa possa verificar a autenticidade dele

  Contexto:
    Dado que a matéria "Algoritmos" é lecionada por "helena@ajudanois.edu"
    E que a matéria "Cálculo" é lecionada por "ricardo@ajudanois.edu"
    E que a configuração dá 10 horas por monitoria a até 2 monitorias
    E que a assinatura dos certificados é de "Marina Oliveira"

  # RN006
  Cenário: A geração cria o certificado aguardando aval
    Dado que "bruno@aluno.edu" foi aprovado em "Algoritmos" no semestre "2025.2"
    Quando o sistema roda a geração automática em "2025-12-31"
    Então o certificado de "bruno@aluno.edu" em "Algoritmos" está "AGUARDANDO_AVAL" na versão 1
    E o histórico do certificado de "bruno@aluno.edu" em "Algoritmos" é "GERACAO"

  Cenário: Quem já tem certificado da matéria no semestre não ganha outro
    Dado que "bruno@aluno.edu" foi aprovado em "Algoritmos" no semestre "2025.2"
    Quando o sistema roda a geração automática em "2025-12-31"
    E o sistema roda a geração automática em "2025-12-31"
    Então "bruno@aluno.edu" tem 1 certificado

  Cenário: A coordenação gera agora os certificados do semestre atual, para a apresentação
    Dado que "bruno@aluno.edu" foi aprovado em "Algoritmos" no semestre atual
    E que sou da coordenação
    Quando eu gero agora os certificados do semestre atual
    Então a ação no certificado é concluída
    E "bruno@aluno.edu" tem 1 certificado

  Cenário: O professor não gera os certificados antes do fim do semestre
    Dado que sou o professor "helena@ajudanois.edu"
    Quando eu gero agora os certificados do semestre atual
    Então a ação no certificado é recusada por falta de autorização

  Cenário: O sistema gera os certificados no último dia do semestre
    Dado que "bruno@aluno.edu" foi aprovado em "Algoritmos" no semestre "2025.2"
    Quando o sistema roda a geração automática em "2025-12-30"
    Então "bruno@aluno.edu" tem 0 certificados
    Quando o sistema roda a geração automática em "2025-12-31"
    Então "bruno@aluno.edu" tem 1 certificado
    E o último responsável no histórico do certificado de "bruno@aluno.edu" em "Algoritmos" é "Sistema"

  # RN007 e RN008
  Cenário: A coordenação vê a prévia e aprova
    Dado que "bruno@aluno.edu" tem um certificado aguardando aval em "Algoritmos" no semestre "2025.2"
    E que sou da coordenação
    Então a prévia do aval do certificado de "bruno@aluno.edu" em "Algoritmos" é de 10 horas, com 0 de 2 monitorias usadas
    Quando eu aprovo o certificado de "bruno@aluno.edu" em "Algoritmos" com a observação "Ótimo trabalho"
    Então a ação no certificado é concluída
    E o certificado de "bruno@aluno.edu" em "Algoritmos" está "DISPONIVEL" na versão 1
    E o certificado de "bruno@aluno.edu" em "Algoritmos" tem 10 horas, o código número 1 do ano e a assinatura de "Marina Oliveira"
    E o certificado de "bruno@aluno.edu" em "Algoritmos" foi aprovado por "coordenacao@ajudanois.edu"
    E "bruno@aluno.edu" é avisado por e-mail com o assunto "Certificado de monitoria disponível"

  # RN007 e RN016
  Cenário: O professor da matéria acompanha o certificado, mas não dá o aval
    Dado que "bruno@aluno.edu" tem um certificado aguardando aval em "Algoritmos" no semestre "2025.2"
    E que sou o professor "helena@ajudanois.edu"
    Então eu vejo o certificado de "bruno@aluno.edu" em "Algoritmos" e o histórico, sem dar o aval
    Quando eu recuso o certificado de "bruno@aluno.edu" em "Algoritmos" com a justificativa "Faltou o relatório"
    Então a ação no certificado é recusada por falta de autorização
    Quando eu aprovo o certificado de "bruno@aluno.edu" em "Algoritmos" com a observação ""
    Então a ação no certificado é recusada por falta de autorização

  Cenário: O professor de outra matéria não vê o certificado
    Dado que "bruno@aluno.edu" tem um certificado aguardando aval em "Algoritmos" no semestre "2025.2"
    E que sou o professor "ricardo@ajudanois.edu"
    Então eu não vejo o certificado de "bruno@aluno.edu" em "Algoritmos"

  Cenário: O monitor não aprova o próprio certificado
    Dado que "bruno@aluno.edu" tem um certificado aguardando aval em "Algoritmos" no semestre "2025.2"
    E que sou o aluno "bruno@aluno.edu"
    Quando eu aprovo o certificado de "bruno@aluno.edu" em "Algoritmos" com a observação ""
    Então a ação no certificado é recusada por falta de autorização

  # RN002
  Cenário: Sem assinatura, nenhum certificado é aprovado
    Dado que "bruno@aluno.edu" tem um certificado aguardando aval em "Algoritmos" no semestre "2025.2"
    E que a assinatura dos certificados foi excluída
    E que sou da coordenação
    Quando eu aprovo o certificado de "bruno@aluno.edu" em "Algoritmos" com a observação ""
    Então a ação no certificado é recusada com a mensagem "Cadastre a assinatura dos certificados antes de aprovar ou reemitir"

  # RN005
  Cenário: Além do limite, o certificado sai sem horas
    Dado que "bruno@aluno.edu" tem um certificado disponível com 10 horas em "Cálculo" no semestre "2024.2"
    E que "bruno@aluno.edu" tem um certificado disponível com 10 horas em "Cálculo" no semestre "2025.1"
    E que "bruno@aluno.edu" tem um certificado aguardando aval em "Algoritmos" no semestre "2025.2"
    E que sou da coordenação
    Então a prévia do aval do certificado de "bruno@aluno.edu" em "Algoritmos" é de 0 horas, com 2 de 2 monitorias usadas
    Quando eu aprovo o certificado de "bruno@aluno.edu" em "Algoritmos" com a observação ""
    Então o certificado de "bruno@aluno.edu" em "Algoritmos" tem 0 horas

  # RN004
  Cenário: Alterar a configuração não muda o certificado emitido
    Dado que "bruno@aluno.edu" tem um certificado aguardando aval em "Algoritmos" no semestre "2025.2"
    E que sou da coordenação
    Quando eu aprovo o certificado de "bruno@aluno.edu" em "Algoritmos" com a observação ""
    E a configuração passa a dar 20 horas por monitoria
    Então o certificado de "bruno@aluno.edu" em "Algoritmos" tem 10 horas

  Cenário: Valem as horas de quando o aluno se inscreveu no processo seletivo
    Dado que "bruno@aluno.edu" tem um certificado aguardando aval em "Algoritmos" no semestre "2025.2"
    E que sou da coordenação
    Quando a configuração passa a dar 20 horas por monitoria
    Então a prévia do aval do certificado de "bruno@aluno.edu" em "Algoritmos" é de 10 horas, com 0 de 2 monitorias usadas
    Quando eu aprovo o certificado de "bruno@aluno.edu" em "Algoritmos" com a observação ""
    Então o certificado de "bruno@aluno.edu" em "Algoritmos" tem 10 horas

  # RN009
  Cenário: A recusa exige justificativa
    Dado que "bruno@aluno.edu" tem um certificado aguardando aval em "Algoritmos" no semestre "2025.2"
    E que sou da coordenação
    Quando eu recuso o certificado de "bruno@aluno.edu" em "Algoritmos" com a justificativa " "
    Então a ação no certificado é recusada com a mensagem "Informe a justificativa da recusa"

  Cenário: A coordenação recusa e depois reabre
    Dado que "bruno@aluno.edu" tem um certificado aguardando aval em "Algoritmos" no semestre "2025.2"
    E que sou da coordenação
    Quando eu recuso o certificado de "bruno@aluno.edu" em "Algoritmos" com a justificativa "Faltou o relatório final"
    Então o certificado de "bruno@aluno.edu" em "Algoritmos" está "RECUSADO" na versão 1
    E "bruno@aluno.edu" é avisado por e-mail com o assunto "Certificado de monitoria recusado"
    Quando eu reabro o certificado de "bruno@aluno.edu" em "Algoritmos"
    Então o certificado de "bruno@aluno.edu" em "Algoritmos" está "AGUARDANDO_AVAL" na versão 1
    E o histórico do certificado de "bruno@aluno.edu" em "Algoritmos" é "GERACAO, RECUSA, REABERTURA"

  # RN011
  Cenário: A coordenação reemite um certificado disponível
    Dado que "bruno@aluno.edu" tem um certificado aguardando aval em "Algoritmos" no semestre "2025.2"
    E que sou da coordenação
    Quando eu aprovo o certificado de "bruno@aluno.edu" em "Algoritmos" com a observação ""
    E a configuração passa a dar 15 horas por monitoria
    E eu reemito o certificado de "bruno@aluno.edu" em "Algoritmos"
    Então a ação no certificado é concluída
    E a versão 1 do certificado de "bruno@aluno.edu" em "Algoritmos" está "CANCELADO"
    E o certificado de "bruno@aluno.edu" em "Algoritmos" está "DISPONIVEL" na versão 2
    E o certificado de "bruno@aluno.edu" em "Algoritmos" tem 10 horas, o código número 2 do ano e a assinatura de "Marina Oliveira"
    E "bruno@aluno.edu" usou 1 monitoria com horas
    E "bruno@aluno.edu" é avisado por e-mail com o assunto "Certificado de monitoria reemitido"

  Cenário: O professor não reemite
    Dado que "bruno@aluno.edu" tem um certificado disponível com 10 horas em "Algoritmos" no semestre "2025.2"
    E que sou o professor "helena@ajudanois.edu"
    Quando eu reemito o certificado de "bruno@aluno.edu" em "Algoritmos"
    Então a ação no certificado é recusada por falta de autorização

  # RN012
  Cenário: A coordenação cancela e a vaga de horas é liberada
    Dado que "bruno@aluno.edu" tem um certificado disponível com 10 horas em "Algoritmos" no semestre "2025.2"
    E que sou da coordenação
    Quando eu cancelo o certificado de "bruno@aluno.edu" em "Algoritmos"
    Então a versão 1 do certificado de "bruno@aluno.edu" em "Algoritmos" está "CANCELADO"
    E "bruno@aluno.edu" usou 0 monitorias com horas
    E o certificado de "bruno@aluno.edu" em "Algoritmos" não pode ser baixado
    E o código do certificado de "bruno@aluno.edu" em "Algoritmos" aparece como cancelado
    E "bruno@aluno.edu" é avisado por e-mail com o assunto "Certificado de monitoria cancelado"

  # RN013 e RN016
  Cenário: O monitor vê e baixa só os próprios certificados, sem o histórico
    Dado que "bruno@aluno.edu" tem um certificado disponível com 10 horas em "Algoritmos" no semestre "2025.2"
    E que "ana@aluno.edu" tem um certificado disponível com 10 horas em "Cálculo" no semestre "2025.2"
    E que sou o aluno "bruno@aluno.edu"
    Então eu vejo e baixo o certificado de "bruno@aluno.edu" em "Algoritmos", sem o histórico
    E eu não vejo o certificado de "ana@aluno.edu" em "Cálculo"
    E o meu resumo é de 1 de 2 monitorias com horas e 10 horas no total

  Cenário: O aluno que não é monitor não tem a página de certificados
    Dado que sou o aluno "lucas@aluno.edu"
    Então eu não tenho a página de certificados

  # RN015
  Cenário: Qualquer pessoa verifica o certificado pelo código
    Dado que "bruno@aluno.edu" tem um certificado disponível com 10 horas em "Algoritmos" no semestre "2025.2"
    Então o código do certificado de "bruno@aluno.edu" em "Algoritmos" é válido
    E o código "AN-2000-999" não existe

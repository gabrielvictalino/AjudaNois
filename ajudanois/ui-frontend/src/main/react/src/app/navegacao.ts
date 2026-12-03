/**
 * Mapa de navegação do site: cada botão do menu e de cada aba da sala leva a uma página própria.
 * Enquanto uma funcionalidade não é programada, a página dela mostra "Em construção" (ver
 * `EmConstrucao`). Ao programar a funcionalidade, a rota dela em `rotas.tsx` passa a carregar as
 * telas reais, e o item continua aqui.
 */

import type { Sala } from './sala/api';

export type Papel = 'COORDENADOR' | 'PROFESSOR' | 'ALUNO';

export const NOMES_PAPEIS: Record<Papel, string> = {
  COORDENADOR: 'Coordenação',
  PROFESSOR: 'Professor',
  ALUNO: 'Aluno',
};

export interface Funcionalidade {
  codigo: string;
  nome: string;
  responsavel: string;
  fase: number;
  resumo: string;
}

export const FUNCIONALIDADES: Record<string, Funcionalidade> = {
  F01: {
    codigo: 'F01',
    nome: 'Gerenciamento de postagens',
    responsavel: 'Carioca',
    fase: 3,
    resumo: 'A coordenação cadastra os tipos de postagem do mural, com nome e cor.',
  },
  F02: {
    codigo: 'F02',
    nome: 'Gerenciar processo seletivo',
    responsavel: 'Vagner',
    fase: 2,
    resumo:
      'O professor cria o processo seletivo, monta o formulário de inscrição, avalia os candidatos e aloca os aprovados nas salas.',
  },
  F03: {
    codigo: 'F03',
    nome: 'Executar processo seletivo',
    responsavel: 'Vagner',
    fase: 2,
    resumo:
      'O aluno envia o histórico do semestre, se inscreve respondendo ao formulário, acompanha o resultado e pode cancelar.',
  },
  F04: {
    codigo: 'F04',
    nome: 'Gerenciamento de salas',
    responsavel: 'David',
    fase: 1,
    resumo:
      'Professores e coordenação criam as salas; alunos entram por convite, código ou QR Code.',
  },
  F05: {
    codigo: 'F05',
    nome: 'Atividades',
    responsavel: 'Carioca',
    fase: 4,
    resumo: 'Questões com pontos, entrega única, regras de atraso, correção e notas.',
  },
  F06: {
    codigo: 'F06',
    nome: 'Publicação de postagens',
    responsavel: 'Carioca',
    fase: 3,
    resumo: 'O mural da sala com aula, atividade, comunicado, material didático, chamada e avaliação.',
  },
  F07: {
    codigo: 'F07',
    nome: 'Canal de comunicação',
    responsavel: 'David',
    fase: 5,
    resumo: 'Conversa individual, comentários das postagens e chat geral da sala.',
  },
  F08: {
    codigo: 'F08',
    nome: 'Certificados de monitoria',
    responsavel: 'David',
    fase: 6,
    resumo: 'Certificado gerado no fim do semestre, com aval, assinatura, horas e verificação pública.',
  },
  F09: {
    codigo: 'F09',
    nome: 'Gerenciamento de usuários',
    responsavel: 'Aline',
    fase: 1,
    resumo: 'E-mails autorizados, papéis, convites e login com e-mail e senha.',
  },
  F10: {
    codigo: 'F10',
    nome: 'Gerenciamento de matérias',
    responsavel: 'Aline',
    fase: 1,
    resumo: 'Cadastro, professores, arquivamento e exclusão das matérias.',
  },
  F11: {
    codigo: 'F11',
    nome: 'Registro de presença',
    responsavel: 'Aline',
    fase: 4,
    resumo: 'Chamada pelo link ou manual, e painel de presença do aluno.',
  },
  F12: {
    codigo: 'F12',
    nome: 'Relatório de monitoria',
    responsavel: 'a definir',
    fase: 4,
    resumo: 'O monitor escreve relatórios da monitoria, lidos pelo professor da sala e pela coordenação.',
  },
  F13: {
    codigo: 'F13',
    nome: 'Avaliação',
    responsavel: 'a definir',
    fase: 4,
    resumo:
      'Alunos avaliam o monitor de forma anônima e podem editar, excluir e ocultar as próprias avaliações.',
  },
  EX01: {
    codigo: 'EX01',
    nome: 'Notificações por e-mail',
    responsavel: 'Vagner',
    fase: 5,
    resumo: 'Avisos do sistema enviados por e-mail a quem aceitou recebê-los.',
  },
};

export interface Pagina {
  /** Texto do botão. */
  rotulo: string;
  /** Caminho da página (rota do React Router). */
  caminho: string;
  /** Título da página. */
  titulo: string;
  funcionalidade: string;
  /** Papéis que veem o item enquanto a página não tem agregado próprio. */
  papeis: Papel[];
  /**
   * Agregado da página, como o backend o responde em GET /backend/autenticacao. Quando informado,
   * o item aparece só para quem tem a autorização `buscar` dele (`autorizacoesDe`), e `papeis` é
   * ignorado.
   */
  agregado?: string;
  /**
   * Página de gestão: aparece só para quem tem alguma ação no agregado além de ler (incluir,
   * alterar, enviar...). Ler não basta: o aluno lê os tipos de postagem no mural, mas não os
   * cadastra.
   */
  gestao?: boolean;
}

export interface SecaoMenu {
  titulo: string;
  paginas: Pagina[];
}

const TODOS: Papel[] = ['COORDENADOR', 'PROFESSOR', 'ALUNO'];

/** Itens do menu lateral, agrupados por seção e filtrados pelo papel de quem está logado. */
export const MENU: SecaoMenu[] = [
  {
    titulo: 'Monitoria',
    paginas: [
      {
        rotulo: 'Minhas salas',
        caminho: '/administrativo/sala/pesquisa',
        agregado: 'sala',
        titulo: 'Minhas salas',
        funcionalidade: 'F04',
        papeis: TODOS,
      },
      {
        rotulo: 'Minha presença',
        caminho: '/sala/chamada/painel',
        agregado: 'chamada',
        titulo: 'Minha presença',
        funcionalidade: 'F11',
        papeis: ['ALUNO'],
      },
      {
        rotulo: 'Mensagens',
        caminho: '/comunicacao/conversa/pesquisa',
        agregado: 'conversa',
        titulo: 'Mensagens',
        funcionalidade: 'F07',
        papeis: TODOS,
      },
      {
        rotulo: 'Relatórios de monitoria',
        caminho: '/sala/relatorio-monitoria/pesquisa',
        agregado: 'relatorioMonitoria',
        titulo: 'Relatórios de monitoria',
        funcionalidade: 'F12',
        papeis: ['COORDENADOR', 'PROFESSOR'],
      },
      {
        rotulo: 'Ver avaliações anônimas',
        caminho: '/sala/avaliacao/minhas',
        titulo: 'Minhas avaliações anônimas',
        funcionalidade: 'F13',
        papeis: ['ALUNO'],
      },
      {
        rotulo: 'Certificados',
        caminho: '/certificacao/certificado/pesquisa',
        agregado: 'certificado',
        titulo: 'Certificados de monitoria',
        funcionalidade: 'F08',
        papeis: TODOS,
      },
      {
        rotulo: 'Notificações por e-mail',
        caminho: '/comunicacao/preferencia-notificacao/visualizacao',
        titulo: 'Notificações por e-mail',
        funcionalidade: 'EX01',
        papeis: TODOS,
      },
    ],
  },
  {
    titulo: 'Seleção de monitores',
    paginas: [
      {
        rotulo: 'Processos seletivos',
        caminho: '/selecao/processo-seletivo/pesquisa',
        agregado: 'processoSeletivo',
        titulo: 'Processos seletivos',
        funcionalidade: 'F02',
        papeis: ['COORDENADOR', 'PROFESSOR'],
      },
      {
        rotulo: 'Processos abertos',
        caminho: '/selecao/inscricao/pesquisa',
        agregado: 'inscricao',
        titulo: 'Processos abertos e minhas inscrições',
        funcionalidade: 'F03',
        papeis: ['ALUNO'],
      },
      {
        rotulo: 'Histórico acadêmico',
        caminho: '/selecao/historico-academico/visualizacao',
        agregado: 'historicoAcademico',
        gestao: true,
        titulo: 'Histórico acadêmico',
        funcionalidade: 'F03',
        papeis: ['ALUNO'],
      },
    ],
  },
  {
    titulo: 'Administração',
    paginas: [
      {
        rotulo: 'Usuários',
        caminho: '/administrativo/usuario/pesquisa',
        agregado: 'usuarioAgregado',
        gestao: true,
        titulo: 'Usuários',
        funcionalidade: 'F09',
        papeis: ['COORDENADOR'],
      },
      {
        rotulo: 'Matérias',
        caminho: '/administrativo/materia/pesquisa',
        agregado: 'materia',
        gestao: true,
        titulo: 'Matérias',
        funcionalidade: 'F10',
        papeis: ['COORDENADOR'],
      },
      {
        rotulo: 'Tipos de postagem',
        caminho: '/sala/tipo-postagem/pesquisa',
        agregado: 'tipoPostagem',
        gestao: true,
        titulo: 'Tipos de postagem',
        funcionalidade: 'F01',
        papeis: ['COORDENADOR'],
      },
      {
        rotulo: 'Avaliações',
        caminho: '/sala/avaliacao/pesquisa',
        titulo: 'Avaliações de todas as salas',
        funcionalidade: 'F13',
        papeis: ['COORDENADOR'],
      },
      {
        rotulo: 'Configurações de certificado',
        caminho: '/certificacao/configuracao/visualizacao',
        agregado: 'assinatura',
        gestao: true,
        titulo: 'Assinatura e horas dos certificados',
        funcionalidade: 'F08',
        papeis: ['COORDENADOR'],
      },
      {
        rotulo: 'Caixa de saída de e-mails',
        caminho: '/comunicacao/notificacao/pesquisa',
        agregado: 'notificacao',
        gestao: true,
        titulo: 'Caixa de saída de e-mails',
        funcionalidade: 'EX01',
        papeis: ['COORDENADOR'],
      },
    ],
  },
];

export interface AbaSala {
  rotulo: string;
  /** Caminho da aba; o identificador da sala vai no parâmetro de consulta `sala`. */
  caminho: string;
  titulo: string;
  funcionalidade: string;
  papeis: Papel[];
  /**
   * Regra pelo papel na sala e pelas autorizações dela: a aba só aparece para quem mexe nela.
   * Enquanto a sala carrega, a aba fica escondida.
   */
  naSala?: (sala: Pick<Sala, 'papel' | 'autorizacoes'>) => boolean;
}

/** Abas da página da sala. Cada aba é uma página com URL própria. */
export const ABAS_SALA: AbaSala[] = [
  { rotulo: 'Mural', caminho: '/sala/postagem/pesquisa', titulo: 'Mural da sala', funcionalidade: 'F06', papeis: TODOS },
  { rotulo: 'Atividades', caminho: '/sala/atividade/pesquisa', titulo: 'Atividades', funcionalidade: 'F05', papeis: TODOS },
  { rotulo: 'Presença', caminho: '/sala/chamada/pesquisa', titulo: 'Presença', funcionalidade: 'F11', papeis: TODOS },
  { rotulo: 'Chat da sala', caminho: '/comunicacao/chat-sala/visualizacao', titulo: 'Chat da sala', funcionalidade: 'F07', papeis: TODOS },
  { rotulo: 'Relatórios', caminho: '/sala/relatorio-monitoria/pesquisa', titulo: 'Relatórios de monitoria da sala', funcionalidade: 'F12', papeis: TODOS, naSala: (sala) => sala.papel !== 'ALUNO' },
  { rotulo: 'Avaliar', caminho: '/sala/avaliacao-avulsa/inclusao', titulo: 'Fazer uma avaliação', funcionalidade: 'F13', papeis: ['ALUNO'], naSala: (sala) => sala.papel === 'ALUNO' },
  { rotulo: 'Avaliações', caminho: '/sala/avaliacao/pesquisa', titulo: 'Avaliações da sala', funcionalidade: 'F13', papeis: ['COORDENADOR', 'PROFESSOR'] },
  { rotulo: 'Pessoas', caminho: '/administrativo/sala/participantes', titulo: 'Pessoas da sala', funcionalidade: 'F04', papeis: TODOS, naSala: ({ autorizacoes: a }) => a.convidar || a.removerAluno || a.gerarCodigo },
];

/** Todas as páginas ainda em construção, para gerar as rotas sem repetir caminhos. */
export function paginasEmConstrucao(): { caminho: string; titulo: string; funcionalidade: string }[] {
  const vistas = new Map<string, { caminho: string; titulo: string; funcionalidade: string }>();
  for (const pagina of [...MENU.flatMap((secao) => secao.paginas), ...ABAS_SALA]) {
    if (!vistas.has(pagina.caminho)) {
      vistas.set(pagina.caminho, pagina);
    }
  }
  return [...vistas.values()];
}

export function papeisDe(autorizacoes: string[]): Papel[] {
  return autorizacoes.filter((a): a is Papel => a in NOMES_PAPEIS);
}

export function podeVer(papeis: Papel[], permitidos: Papel[]): boolean {
  return papeis.some((papel) => permitidos.includes(papel));
}

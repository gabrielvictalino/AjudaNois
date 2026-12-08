import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../d5';

/** F02 - Gerenciar processo seletivo: chamadas ao backend. */

const BASE = '/backend/selecao/processo-seletivo';
export const CAMINHO_PROCESSOS = '/selecao/processo-seletivo/pesquisa';
export const CAMINHO_NOVO_PROCESSO = '/selecao/processo-seletivo/inclusao';

const raiz = (id: string) => `/selecao/processo-seletivo/${encodeURIComponent(id)}`;
export const caminhoProcesso = (id: string) => `${raiz(id)}/visualizacao`;
export const caminhoAlteracao = (id: string) => `${raiz(id)}/alteracao`;
export const caminhoExclusao = (id: string) => `${raiz(id)}/exclusao`;
export const caminhoFormulario = (id: string) => `${raiz(id)}/formulario`;
export const caminhoInscricoes = (id: string) => `${raiz(id)}/inscricoes`;
export const caminhoAvaliacao = (id: string, inscricao: string) =>
  `${raiz(id)}/avaliacao?inscricao=${encodeURIComponent(inscricao)}`;

export type SituacaoProcesso = 'INSCRICOES_ABERTAS' | 'EM_AVALIACAO' | 'FINALIZADO' | 'CANCELADO';
export type SituacaoInscricao = 'INSCRITA' | 'APROVADA' | 'REPROVADA' | 'CANCELADA';
export type TipoPergunta =
  'TEXTO_CURTO' | 'TEXTO_LONGO' | 'MULTIPLA_ESCOLHA' | 'CAIXAS_SELECAO' | 'ENVIO_ARQUIVO';

export const TIPOS_PERGUNTA: { valor: TipoPergunta; rotulo: string }[] = [
  { valor: 'TEXTO_CURTO', rotulo: 'Texto curto' },
  { valor: 'TEXTO_LONGO', rotulo: 'Texto longo' },
  { valor: 'MULTIPLA_ESCOLHA', rotulo: 'Múltipla escolha' },
  { valor: 'CAIXAS_SELECAO', rotulo: 'Caixas de seleção' },
  { valor: 'ENVIO_ARQUIVO', rotulo: 'Envio de arquivo' },
];

export const tipoDeMarcar = (tipo: TipoPergunta) =>
  tipo === 'MULTIPLA_ESCOLHA' || tipo === 'CAIXAS_SELECAO';

export interface Pessoa {
  email: string;
  nome: string;
}

export interface AutorizacoesProcesso {
  incluir: boolean;
  buscar: boolean;
  alterar: boolean;
  excluir: boolean;
  cancelar: boolean;
  montarFormulario: boolean;
  avaliar: boolean;
  finalizar: boolean;
}

export interface ProcessoResumo {
  identificador: string;
  titulo: string;
  materiaCodigo: string;
  materiaNome: string;
  semestre: string;
  vagas: number;
  inicio: string;
  fim: string;
  situacao: SituacaoProcesso;
  inscritos: number;
  vagasPreenchidas: number;
}

export interface SalaDoProcesso {
  identificador: string;
  nome: string;
  monitores: number;
  maximoMonitores: number;
  ativa: boolean;
}

export interface MateriaComSalas {
  identificador: string;
  codigo: string;
  nome: string;
  salas: SalaDoProcesso[];
}

export interface Pergunta {
  enunciado: string;
  tipo: TipoPergunta;
  obrigatoria: boolean;
  opcoes: string[];
}

export interface PerguntaNumerada extends Pergunta {
  numero: number;
}

export interface Processo {
  identificador: string;
  titulo: string;
  materia: string;
  materiaCodigo: string;
  materiaNome: string;
  semestre: string;
  vagas: number;
  inicio: string;
  fim: string;
  salas: SalaDoProcesso[];
  notaMinima: number | null;
  descricao: string | null;
  responsavel: Pessoa;
  situacao: SituacaoProcesso;
  versaoFormulario: number;
  perguntas: PerguntaNumerada[];
  candidatos: number;
  vagasPreenchidas: number;
  aguardando: number;
  /** A inscrição do aluno logado no processo (F03), quando há. */
  minhaInscricao: {
    identificador: string;
    situacao: 'INSCRITO' | 'AGUARDANDO_RESULTADO' | 'APROVADO' | 'REPROVADO' | 'CANCELADO';
    ativa: boolean;
  } | null;
  autorizacoes: AutorizacoesProcesso;
}

export interface FormularioInscricao {
  identificador: string;
  titulo: string;
  situacao: SituacaoProcesso;
  versao: number;
  perguntas: PerguntaNumerada[];
  bloqueado: boolean;
  autorizacoes: AutorizacoesProcesso;
}

export interface CandidatoResumo {
  inscricao: string;
  aluno: Pessoa;
  matricula: string | null;
  inscritaEm: string;
  situacao: SituacaoInscricao;
  salas: string[];
}

export interface Inscricoes {
  identificador: string;
  titulo: string;
  situacao: SituacaoProcesso;
  vagas: number;
  vagasPreenchidas: number;
  candidatos: CandidatoResumo[];
  autorizacoes: AutorizacoesProcesso;
}

export interface Candidato {
  processo: string;
  titulo: string;
  situacao: SituacaoProcesso;
  vagas: number;
  vagasPreenchidas: number;
  inscricao: string;
  aluno: Pessoa;
  matricula: string | null;
  inscritaEm: string;
  situacaoInscricao: SituacaoInscricao;
  versaoFormulario: number;
  respostas: { numero: number; enunciado: string; tipo: TipoPergunta; valores: string[] }[];
  historico: {
    semestre: string;
    enviadoEm: string;
    valeNoSemestre: boolean;
    mediaNaMateria: number | null;
    disciplinas: { codigo: string; nome: string; media: number }[];
  } | null;
  salas: SalaDoProcesso[];
  salasAlocadas: string[];
  autorizacoes: AutorizacoesProcesso;
}

export interface DadosProcesso {
  titulo: string;
  materia: string;
  semestre: string;
  vagas: number;
  inicio: string;
  fim: string;
  salas: string[];
  notaMinima: number | null;
  descricao: string | null;
}

export interface Pesquisa {
  termo?: string;
  situacao?: SituacaoProcesso;
}

interface ResultadoPesquisa {
  resultado: { projecoes: ProcessoResumo[]; total: number };
}

export const chaveProcessos = ['processoSeletivo'] as const;

export function consultaProcessos(pesquisa: Pesquisa = {}) {
  const parametros = new URLSearchParams({
    ordenacao: 'INICIO',
    descendente: 'true',
    tamanhoPagina: '1000',
  });
  if (pesquisa.situacao) parametros.set('situacao', pesquisa.situacao);
  if (pesquisa.termo) parametros.set('termo', pesquisa.termo);
  return queryOptions({
    queryKey: [...chaveProcessos, 'pesquisa', pesquisa],
    queryFn: async () =>
      (await chamarApi<ResultadoPesquisa>(`${BASE}/pesquisa?${parametros}`)).resultado.projecoes,
  });
}

const obter = <T>(id: string, nome: string) =>
  chamarApi<T>(`${BASE}/${encodeURIComponent(id)}/${nome}`);

export const consultaProcesso = (id: string) =>
  queryOptions({
    queryKey: [...chaveProcessos, 'processo', id],
    queryFn: () => obter<Processo>(id, 'visualizacao'),
  });

export const consultaFormulario = (id: string) =>
  queryOptions({
    queryKey: [...chaveProcessos, 'formulario', id],
    queryFn: () => obter<FormularioInscricao>(id, 'formulario'),
  });

export const consultaInscricoes = (id: string) =>
  queryOptions({
    queryKey: [...chaveProcessos, 'inscricoes', id],
    queryFn: () => obter<Inscricoes>(id, 'inscricoes'),
  });

export const consultaCandidato = (id: string, inscricao: string) =>
  queryOptions({
    queryKey: [...chaveProcessos, 'candidato', id, inscricao],
    queryFn: () => obter<Candidato>(id, `avaliacao?inscricao=${encodeURIComponent(inscricao)}`),
  });

export const consultaOpcoes = queryOptions({
  queryKey: [...chaveProcessos, 'opcoes'],
  queryFn: () => chamarApi<MateriaComSalas[]>(`${BASE}/opcoes`),
});

const acao = (id: string, nome: string, corpo?: unknown) =>
  chamarApi(`${BASE}/${encodeURIComponent(id)}/${nome}`, { method: 'POST', corpo });

export const criarProcesso = (dados: DadosProcesso) =>
  chamarApi<{ identificador: string }>(`${BASE}/criar`, { method: 'POST', corpo: dados });
export const editarProcesso = (id: string, dados: DadosProcesso) => acao(id, 'editar', dados);
export const excluirProcesso = (id: string) => acao(id, 'excluir');
export const cancelarProcesso = (id: string) => acao(id, 'cancelar');
export const finalizarProcesso = (id: string) => acao(id, 'finalizar');
export const finalizarInscricoes = (id: string) => acao(id, 'finalizar-inscricoes');
export const salvarFormulario = (id: string, perguntas: Pergunta[]) =>
  acao(id, 'salvar-formulario', { perguntas });
export const aprovarCandidato = (id: string, inscricao: string, salas: string[]) =>
  acao(id, 'aprovar', { inscricao, salas });
export const reprovarCandidato = (id: string, inscricao: string) =>
  acao(id, 'reprovar', { inscricao });

export function formatarData(data: string | null): string {
  if (!data) return '—';
  const [ano, mes, dia] = data.slice(0, 10).split('-');
  return `${dia}/${mes}/${ano}`;
}

export function formatarDataHora(data: string): string {
  return `${formatarData(data)} ${data.slice(11, 16)}`;
}

/** Semestre do dia (RN002): 2027.1 vai de janeiro a junho, 2027.2 de julho a dezembro. */
export function semestreAtual(hoje = new Date()): string {
  return `${hoje.getFullYear()}.${hoje.getMonth() < 6 ? 1 : 2}`;
}

import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../d5';

/** F04 - Gerenciamento de salas: chamadas ao backend. */

const BASE = '/backend/administrativo/sala';
export const CAMINHO_SALAS = '/administrativo/sala/pesquisa';
export const CAMINHO_EXCLUIDAS = '/administrativo/sala/excluidas';
export const CAMINHO_ENTRADA = '/administrativo/sala/entrada';
export const CAMINHO_NOVA_SALA = '/administrativo/sala/inclusao';

export const caminhoSala = (id: string) =>
  `/administrativo/sala/${encodeURIComponent(id)}/visualizacao`;
export const caminhoParticipantes = (id: string) =>
  `/administrativo/sala/${encodeURIComponent(id)}/participantes`;

export type SituacaoSala = 'ATIVA' | 'ARQUIVADA' | 'EXCLUIDA';
export type Aba = 'ATIVAS' | 'ARQUIVADAS' | 'EXCLUIDAS';
export type SituacaoConvite = 'PENDENTE' | 'ACEITO' | 'RECUSADO' | 'EXPIRADO';
export type PapelNaSala = 'PROFESSOR' | 'MONITOR' | 'ALUNO' | 'COORDENACAO';

export interface SalaResumo {
  identificador: string;
  nome: string;
  materiaCodigo: string;
  materiaNome: string;
  situacao: SituacaoSala;
  prazoRestauracao: string | null;
  quantidadeAlunos: number;
  quantidadeMonitores: number;
  maximoMonitores: number;
}

export interface Pessoa {
  email: string;
  nome: string;
}

export interface Convite {
  aluno: Pessoa;
  enviadoEm: string;
  validade: string;
  situacao: SituacaoConvite;
}

export interface AutorizacoesSala {
  incluir: boolean;
  buscar: boolean;
  alterar: boolean;
  excluir: boolean;
  gerenciar: boolean;
  arquivar: boolean;
  desarquivar: boolean;
  gerarCodigo: boolean;
  convidar: boolean;
  removerAluno: boolean;
  restaurar: boolean;
  sair: boolean;
}

export interface Sala {
  identificador: string;
  nome: string;
  descricao: string | null;
  materia: string;
  materiaCodigo: string;
  materiaNome: string;
  materiaArquivada: boolean;
  professores: Pessoa[];
  monitores: Pessoa[];
  alunos: Pessoa[];
  /** Só para quem gerencia a sala (RN005). */
  maximoMonitores: number | null;
  codigoConvite: string | null;
  convites: Convite[];
  criadaPor: Pessoa;
  situacao: SituacaoSala;
  excluidaEm: string | null;
  prazoRestauracao: string | null;
  papel: PapelNaSala;
  autorizacoes: AutorizacoesSala;
}

export interface MateriaOpcao {
  identificador: string;
  codigo: string;
  nome: string;
  professores: Pessoa[];
}

export interface ConvitePendente {
  sala: string;
  nome: string;
  materiaCodigo: string;
  materiaNome: string;
  validade: string;
}

export interface DadosSala {
  nome: string;
  materia: string;
  descricao: string | null;
  professores: string[];
  maximoMonitores: number;
}

export interface ResultadoConvite {
  convidados: string[];
  recusados: { email: string; motivo: string }[];
}

export interface Pesquisa {
  termo?: string;
  /** Sem aba vêm as ativas e as arquivadas (a lista do aluno). */
  aba?: Aba;
}

interface ResultadoPesquisa {
  resultado: { projecoes: SalaResumo[]; total: number };
}

export const chaveSalas = ['sala'] as const;

export function consultaSalas(pesquisa: Pesquisa = {}) {
  const parametros = new URLSearchParams({ ordenacao: 'NOME', tamanhoPagina: '1000' });
  if (pesquisa.aba) {
    parametros.set('aba', pesquisa.aba);
  }
  if (pesquisa.termo) {
    parametros.set('termo', pesquisa.termo);
  }
  return queryOptions({
    queryKey: [...chaveSalas, 'pesquisa', pesquisa],
    queryFn: async () =>
      (await chamarApi<ResultadoPesquisa>(`${BASE}/pesquisa?${parametros}`)).resultado.projecoes,
  });
}

export function consultaSala(identificador: string) {
  return queryOptions({
    queryKey: [...chaveSalas, 'sala', identificador],
    queryFn: () => chamarApi<Sala>(`${BASE}/${encodeURIComponent(identificador)}/visualizacao`),
  });
}

export const consultaMateriasParaSala = queryOptions({
  queryKey: [...chaveSalas, 'materias'],
  queryFn: () => chamarApi<MateriaOpcao[]>(`${BASE}/materias`),
});

export const consultaMeusConvites = queryOptions({
  queryKey: [...chaveSalas, 'convites'],
  queryFn: () => chamarApi<ConvitePendente[]>(`${BASE}/convites`),
});

const acao = (identificador: string, nome: string, corpo?: unknown) =>
  chamarApi(`${BASE}/${encodeURIComponent(identificador)}/${nome}`, { method: 'POST', corpo });

export const criarSala = (dados: DadosSala) =>
  chamarApi<{ identificador: string }>(`${BASE}/criar`, { method: 'POST', corpo: dados });

export const editarSala = (identificador: string, dados: DadosSala) =>
  acao(identificador, 'editar', dados);

export const arquivarSala = (identificador: string, arquivar: boolean) =>
  acao(identificador, arquivar ? 'arquivar' : 'desarquivar');

export const excluirSala = (identificador: string) => acao(identificador, 'excluir');

export const restaurarSala = (identificador: string) => acao(identificador, 'restaurar');

export const gerarCodigo = (identificador: string) =>
  chamarApi<{ codigo: string }>(`${BASE}/${encodeURIComponent(identificador)}/gerar-codigo`, {
    method: 'POST',
  });

export const convidarAlunos = (identificador: string, emails: string) =>
  chamarApi<ResultadoConvite>(`${BASE}/${encodeURIComponent(identificador)}/convidar`, {
    method: 'POST',
    corpo: { emails },
  });

export const entrarNaSala = (codigo: string) =>
  chamarApi<{ identificador: string }>(`${BASE}/entrar`, { method: 'POST', corpo: { codigo } });

export const responderConvite = (identificador: string, aceitar: boolean) =>
  acao(identificador, aceitar ? 'aceitar-convite' : 'recusar-convite');

export const sairDaSala = (identificador: string) => acao(identificador, 'sair');

export const removerAluno = (identificador: string, email: string) =>
  acao(identificador, 'remover-aluno', { email });

/** Link que o QR Code da sala leva: a página de entrada já com o código (RN007). */
export function linkEntrada(codigo: string): string {
  return `${window.location.origin}${CAMINHO_ENTRADA}?codigo=${encodeURIComponent(codigo)}`;
}

export function formatarData(data: string | null): string {
  if (!data) {
    return '—';
  }
  const [ano, mes, dia] = data.slice(0, 10).split('-');
  return `${dia}/${mes}/${ano}`;
}

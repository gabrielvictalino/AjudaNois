import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../d5';

/** F11 - Registro de presença: chamadas ao backend. */

const BASE = '/backend/sala/chamada';
export const CAMINHO_PAINEL = '/sala/chamada/painel';

export const caminhoPresencaSala = (sala: string) =>
  `/sala/chamada/pesquisa?sala=${encodeURIComponent(sala)}`;
export const caminhoAbertura = (sala: string, aula?: string) =>
  `/sala/chamada/abertura?sala=${encodeURIComponent(sala)}${
    aula ? `&aula=${encodeURIComponent(aula)}` : ''
  }`;
export const caminhoResumo = (sala: string) =>
  `/sala/chamada/frequencia?sala=${encodeURIComponent(sala)}`;
export const caminhoChamada = (id: string) =>
  `/sala/chamada/${encodeURIComponent(id)}/visualizacao`;
export const caminhoAlteracao = (id: string) => `/sala/chamada/${encodeURIComponent(id)}/alteracao`;

export type FormaRegistro = 'PELO_LINK' | 'MANUAL';
export type SituacaoChamada = 'ABERTA' | 'ENCERRADA' | 'CANCELADA';

export interface Pessoa {
  email: string;
  nome: string;
}

export interface ChamadaResumo {
  identificador: string;
  titulo: string;
  dia: string;
  forma: FormaRegistro;
  situacao: SituacaoChamada;
  abertaEm: string;
  encerradaEm: string | null;
  quantidadeAlunos: number;
  quantidadePresentes: number;
}

export interface AutorizacoesChamada {
  incluir: boolean;
  buscar: boolean;
  alterar: boolean;
  excluir: boolean;
  gerenciar: boolean;
  marcarPresenca: boolean;
}

export interface AlunoNaChamada {
  aluno: Pessoa;
  presente: boolean;
  registradaEm: string | null;
  manual: boolean;
  responsavel: Pessoa | null;
  naSala: boolean;
}

export interface Chamada {
  identificador: string;
  sala: string;
  nomeSala: string;
  titulo: string;
  dia: string;
  forma: FormaRegistro;
  limiteHoras: number | null;
  prazo: string;
  codigo: string | null;
  abertaPor: Pessoa;
  abertaEm: string;
  encerradaEm: string | null;
  situacao: SituacaoChamada;
  alunos: AlunoNaChamada[];
  presentes: number;
  autorizacoes: AutorizacoesChamada;
}

export interface Abertura {
  sala: string;
  nomeSala: string;
  situacaoSala: 'ATIVA' | 'ARQUIVADA' | 'EXCLUIDA';
  gerencia: boolean;
  chamadaDeHoje: string | null;
}

export interface PresencaPeloLink {
  chamada: string;
  sala: string;
  nomeSala: string;
  titulo: string;
  dia: string;
  forma: FormaRegistro;
  situacao: SituacaoChamada;
  participa: boolean;
  presente: boolean;
  registradaEm: string | null;
  podeMarcar: boolean;
}

export interface FrequenciaAluno {
  aluno: Pessoa;
  presencas: number;
  chamadas: number;
  percentual: number | null;
  naSala: boolean;
}

export interface FrequenciaSala {
  sala: string;
  nomeSala: string;
  chamadasEncerradas: number;
  alunos: FrequenciaAluno[];
}

export interface ChamadaDoAluno {
  identificador: string;
  dia: string;
  titulo: string;
  situacao: SituacaoChamada;
  presente: boolean;
  /** Só quando o aluno ainda pode marcar presença pelo link. */
  codigo?: string | null;
}

export interface PresencaNaSala {
  sala: string;
  nomeSala: string;
  naSala: boolean;
  presencas: number;
  chamadas: number;
  percentual: number | null;
  chamadasDoAluno: ChamadaDoAluno[];
}

export interface DadosAbertura {
  sala: string;
  titulo: string;
  forma: FormaRegistro;
  limiteHoras: number | null;
  /** Aula do mural ligada à chamada (RN003); vazio na chamada avulsa. */
  aula: string | null;
}

export const chaveChamadas = ['chamada'] as const;

export function consultaChamadas(sala: string) {
  const parametros = new URLSearchParams({
    sala,
    ordenacao: 'DIA',
    descendente: 'true',
    tamanhoPagina: '1000',
  });
  return queryOptions({
    queryKey: [...chaveChamadas, 'pesquisa', sala],
    queryFn: async () =>
      (
        await chamarApi<{ resultado: { projecoes: ChamadaResumo[] } }>(
          `${BASE}/pesquisa?${parametros}`,
        )
      ).resultado.projecoes,
  });
}

export function consultaChamada(id: string) {
  return queryOptions({
    queryKey: [...chaveChamadas, 'chamada', id],
    queryFn: () => chamarApi<Chamada>(`${BASE}/${encodeURIComponent(id)}/visualizacao`),
  });
}

export function consultaAbertura(sala: string) {
  return queryOptions({
    queryKey: [...chaveChamadas, 'abertura', sala],
    queryFn: () => chamarApi<Abertura>(`${BASE}/abertura?sala=${encodeURIComponent(sala)}`),
  });
}

export function consultaPresencaPeloLink(codigo: string) {
  return queryOptions({
    queryKey: [...chaveChamadas, 'presenca', codigo],
    queryFn: () =>
      chamarApi<PresencaPeloLink>(`${BASE}/presenca?codigo=${encodeURIComponent(codigo)}`),
  });
}

export function consultaFrequencia(sala: string) {
  return queryOptions({
    queryKey: [...chaveChamadas, 'frequencia', sala],
    queryFn: () => chamarApi<FrequenciaSala>(`${BASE}/frequencia?sala=${encodeURIComponent(sala)}`),
  });
}

export function consultaMinhaPresenca(sala: string) {
  return queryOptions({
    queryKey: [...chaveChamadas, 'minha-presenca', sala],
    queryFn: () =>
      chamarApi<PresencaNaSala>(`${BASE}/minha-presenca?sala=${encodeURIComponent(sala)}`),
  });
}

export const consultaPainel = queryOptions({
  queryKey: [...chaveChamadas, 'painel'],
  queryFn: () => chamarApi<PresencaNaSala[]>(`${BASE}/painel`),
});

const acao = (id: string, nome: string, corpo?: unknown) =>
  chamarApi(`${BASE}/${encodeURIComponent(id)}/${nome}`, { method: 'POST', corpo });

export const abrirChamada = (dados: DadosAbertura) =>
  chamarApi<{ identificador: string }>(`${BASE}/abrir`, { method: 'POST', corpo: dados });

export const editarChamada = (id: string, titulo: string) => acao(id, 'editar', { titulo });
export const marcarPresenca = (id: string, aluno: string) => acao(id, 'marcar', { aluno });
export const retirarPresenca = (id: string, aluno: string) => acao(id, 'retirar', { aluno });
export const encerrarChamada = (id: string) => acao(id, 'encerrar');
export const cancelarChamada = (id: string) => acao(id, 'cancelar');
export const marcarPresencaPeloLink = (codigo: string) =>
  chamarApi(`${BASE}/marcar-presenca`, { method: 'POST', corpo: { codigo } });

/** Link de presença que quem abriu a chamada copia e envia aos alunos (RN003). */
export function linkPresenca(codigo: string): string {
  return `${window.location.origin}/sala/chamada/presenca?codigo=${encodeURIComponent(codigo)}`;
}

export function formatarData(data: string | null): string {
  if (!data) {
    return '—';
  }
  const [ano, mes, dia] = data.slice(0, 10).split('-');
  return `${dia}/${mes}/${ano}`;
}

export function formatarHora(momento: string | null): string {
  return momento ? momento.slice(11, 16) : '—';
}

export function formatarMomento(momento: string | null): string {
  return momento ? `${formatarData(momento)} às ${formatarHora(momento)}` : '—';
}

export const ROTULOS_FORMA: Record<FormaRegistro, string> = {
  PELO_LINK: 'Pelo link',
  MANUAL: 'Manual',
};

/**
 * Chamada no mural da sala (RN013). O código vem só para o aluno que ainda pode marcar presença pelo
 * link; a aula, quando a chamada está ligada a uma (RN003).
 */
export interface ChamadaNoMural {
  identificador: string;
  titulo: string;
  dia: string;
  abertaEm: string;
  forma: FormaRegistro;
  situacao: SituacaoChamada;
  aula: string | null;
  presente: boolean;
  codigo: string | null;
}

export function consultaChamadasNoMural(sala: string) {
  return queryOptions({
    queryKey: [...chaveChamadas, 'mural', sala],
    queryFn: () => chamarApi<ChamadaNoMural[]>(`${BASE}/mural?sala=${encodeURIComponent(sala)}`),
  });
}

/** Página do link de presença, com o botão "Estou presente" (RN004). */
export const caminhoPresencaPeloLink = (codigo: string) =>
  `/sala/chamada/presenca?codigo=${encodeURIComponent(codigo)}`;

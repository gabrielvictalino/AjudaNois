import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../d5';

/** F01 - Gerenciamento de postagens: chamadas ao backend dos tipos de postagem. */

const BASE = '/backend/sala/tipo-postagem';

export type TipoSistema =
  'AULA' | 'ATIVIDADE' | 'COMUNICADO' | 'MATERIAL_DIDATICO' | 'CHAMADA' | 'AVALIACAO' | 'EXTRA';

/** Linha da pesquisa (projeção). */
export interface TipoPostagemResumo {
  identificador: string;
  nome: string;
  cor: string;
  corTexto: string;
  descricao: string | null;
  ativo: boolean;
  sistema: TipoSistema | null;
  doSistema: boolean;
}

/** O agregado, como o backend o recebe e o devolve. */
export interface TipoPostagem {
  identificador?: string | null;
  nome: string;
  cor: string;
  descricao?: string | null;
  ativo?: boolean;
  sistema?: TipoSistema | null;
}

export interface Pesquisa {
  /** `undefined` traz ativos e desativados. */
  ativo?: boolean;
  nome?: string;
}

interface ResultadoPesquisa {
  resultado: { projecoes: TipoPostagemResumo[]; total: number };
}

interface RecursoAgregado {
  agregado: TipoPostagem;
}

export const chaveTiposPostagem = ['tipo-postagem'] as const;

export function consultaTipos(pesquisa: Pesquisa = {}) {
  const parametros = new URLSearchParams({ ordenacao: 'NOME', tamanhoPagina: '1000' });
  if (pesquisa.ativo !== undefined) {
    parametros.set('ativo', String(pesquisa.ativo));
  }
  if (pesquisa.nome) {
    parametros.set('nome', pesquisa.nome);
  }
  return queryOptions({
    queryKey: [...chaveTiposPostagem, 'pesquisa', pesquisa],
    queryFn: async () =>
      (await chamarApi<ResultadoPesquisa>(`${BASE}/pesquisa?${parametros}`)).resultado.projecoes,
  });
}

export function consultaTipo(identificador: string) {
  return queryOptions({
    queryKey: [...chaveTiposPostagem, 'tipo', identificador],
    queryFn: async () =>
      (await chamarApi<RecursoAgregado>(`${BASE}/${identificador}/alteracao`)).agregado,
  });
}

export function consultaQuantidadePostagens(identificador: string) {
  return queryOptions({
    queryKey: [...chaveTiposPostagem, 'quantidade-postagens', identificador],
    queryFn: () => chamarApi<number>(`${BASE}/${identificador}/quantidade-postagens`),
  });
}

export function consultaInclusaoTipo() {
  return queryOptions({
    queryKey: [...chaveTiposPostagem, 'inclusao'],
    queryFn: () => chamarApi(`${BASE}/inclusao`),
  });
}

export function incluirTipo(tipo: TipoPostagem) {
  return chamarApi(`${BASE}/incluir`, { method: 'POST', corpo: tipo });
}

export function alterarTipo(identificador: string, tipo: TipoPostagem) {
  return chamarApi(`${BASE}/${identificador}/alterar`, { method: 'POST', corpo: tipo });
}

export function excluirTipo(identificador: string) {
  return chamarApi(`${BASE}/${identificador}/excluir`, { method: 'POST' });
}

export function desativarTipo(identificador: string) {
  return chamarApi(`${BASE}/${identificador}/desativar`, { method: 'POST' });
}

export function reativarTipo(identificador: string) {
  return chamarApi(`${BASE}/${identificador}/reativar`, { method: 'POST' });
}

/** Paleta sugerida (RN003); o seletor livre permite qualquer outra cor. */
export const PALETA = [
  '#D32F2F',
  '#1E6FD9',
  '#E0A800',
  '#2E9D5B',
  '#5F5E5A',
  '#7B4FD1',
  '#E07A1F',
  '#D4537E',
  '#0F8A8A',
];

/**
 * Cor do texto (preto ou branco) sobre a etiqueta, pelo contraste com a cor de fundo (RN004). É a
 * mesma conta do backend (`Cor.corDoTexto`), repetida aqui para a prévia enquanto a cor é escolhida.
 */
export function corDoTexto(cor: string): string {
  if (!/^#[0-9a-fA-F]{6}$/.test(cor)) {
    return '#000000';
  }
  const canal = (inicio: number) => {
    const c = parseInt(cor.slice(inicio, inicio + 2), 16) / 255;
    return c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4;
  };
  const luminancia = 0.2126 * canal(1) + 0.7152 * canal(3) + 0.0722 * canal(5);
  return luminancia > 0.179 ? '#000000' : '#FFFFFF';
}

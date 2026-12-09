import { queryOptions } from '@tanstack/react-query';
import { comAba, chamarApi, type IAgregadoAutorizacoes } from '../../d5';

/** F12 - Relatório de monitoria: chamadas ao backend. */

const BASE = '/backend/sala/relatorio-monitoria';
export const AGREGADO = 'relatorioMonitoria';

export type SituacaoRelatorio = 'RASCUNHO' | 'ENVIADO' | 'EXCLUIDO';

export interface AutorizacoesRelatorio extends IAgregadoAutorizacoes {
  /** Ver o relatório na lista, inclusive o excluído (RN008). */
  visualizar: boolean;
  enviar: boolean;
}

export interface RelatorioResumo {
  identificador: string;
  sala: string;
  /** Vazio no relatório excluído (RN008), como o título e o período. */
  salaNome: string | null;
  monitor: string;
  monitorNome: string;
  titulo: string | null;
  inicio: string | null;
  fim: string | null;
  situacao: SituacaoRelatorio;
  enviadoEm: string | null;
  excluidoEm: string | null;
}

/** Anexo listado na página do relatório (RN003); vazio no excluído (RN008). */
export interface AnexoResumo {
  indice: number;
  nome: string;
  tipoConteudo: string;
  tamanho: number;
}

/** Anexo como o backend recebe, com o conteúdo em Base64. */
export interface AnexoRelatorio {
  nome: string;
  tipoConteudo: string;
  conteudo: string;
}

export const ANEXOS_MAXIMO = 3;

export interface RelatorioDetalhes extends RelatorioResumo {
  texto: string | null;
  anexos: AnexoResumo[];
  autorizacoes: AutorizacoesRelatorio;
}

/** O relatório como o backend recebe na inclusão e na alteração. */
export interface Relatorio {
  identificador?: string | null;
  sala: string;
  monitor: string;
  titulo: string;
  periodo: { inicio: string; fim: string };
  texto: string;
  anexos: AnexoRelatorio[];
  situacao?: SituacaoRelatorio;
}

export interface SalaDoMonitor {
  identificador: string;
  nome: string;
}

export interface Pesquisa {
  sala?: string;
  monitor?: string;
  situacao?: SituacaoRelatorio;
}

interface ResultadoPesquisa {
  resultado: { projecoes: RelatorioResumo[]; total: number };
}

export const chaveRelatorios = ['relatorio-monitoria'] as const;

/** Página da funcionalidade; com a sala, é a aba "Relatórios" dela. */
export function caminhoPesquisa(sala?: string | null) {
  const caminho = '/sala/relatorio-monitoria/pesquisa';
  return sala ? `${caminho}?sala=${encodeURIComponent(sala)}` : caminho;
}

/** Caminho de uma parte do relatório, levando a sala de onde a pessoa veio. */
export function caminhoRelatorio(
  identificador: string,
  recurso: 'visualizacao' | 'alteracao' | 'exclusao',
  sala?: string | null,
) {
  const caminho = `/sala/relatorio-monitoria/${encodeURIComponent(identificador)}/${recurso}`;
  return sala ? `${caminho}?sala=${encodeURIComponent(sala)}` : caminho;
}

export function caminhoInclusao(sala?: string | null) {
  const caminho = '/sala/relatorio-monitoria/inclusao';
  return sala ? `${caminho}?sala=${encodeURIComponent(sala)}` : caminho;
}

export function consultaRelatorios(pesquisa: Pesquisa = {}) {
  const parametros = new URLSearchParams({
    ordenacao: 'IDENTIFICADOR',
    descendente: 'true',
    tamanhoPagina: '1000',
  });
  for (const [chave, valor] of Object.entries(pesquisa)) {
    if (valor) {
      parametros.set(chave, valor);
    }
  }
  return queryOptions({
    queryKey: [...chaveRelatorios, 'pesquisa', pesquisa],
    queryFn: async () =>
      (await chamarApi<ResultadoPesquisa>(`${BASE}/pesquisa?${parametros}`)).resultado.projecoes,
  });
}

export const consultaInclusao = queryOptions({
  queryKey: [...chaveRelatorios, 'inclusao'],
  queryFn: () => chamarApi<{ salas: SalaDoMonitor[] }>(`${BASE}/inclusao`),
});

export function consultaRelatorio(identificador: string) {
  return queryOptions({
    queryKey: [...chaveRelatorios, 'visualizacao', identificador],
    queryFn: () =>
      chamarApi<RelatorioDetalhes>(`${BASE}/${encodeURIComponent(identificador)}/visualizacao`),
  });
}

export function consultaAlteracao(identificador: string) {
  return queryOptions({
    queryKey: [...chaveRelatorios, 'alteracao', identificador],
    queryFn: async () =>
      (
        await chamarApi<{ agregado: Relatorio }>(
          `${BASE}/${encodeURIComponent(identificador)}/alteracao`,
        )
      ).agregado,
  });
}

export function consultaExclusao(identificador: string) {
  return queryOptions({
    queryKey: [...chaveRelatorios, 'exclusao', identificador],
    queryFn: async () =>
      (
        await chamarApi<{ agregado: Relatorio }>(
          `${BASE}/${encodeURIComponent(identificador)}/exclusao`,
        )
      ).agregado,
  });
}

/** Abre o anexo do relatório pela posição. */
export const urlAnexo = (identificador: string, indice: number) =>
  comAba(`${BASE}/${encodeURIComponent(identificador)}/anexo/${indice}`);

export const incluirRelatorio = (relatorio: Relatorio) =>
  chamarApi(`${BASE}/incluir`, { method: 'POST', corpo: relatorio });

export const alterarRelatorio = (identificador: string, relatorio: Relatorio) =>
  chamarApi(`${BASE}/${encodeURIComponent(identificador)}/alterar`, {
    method: 'POST',
    corpo: relatorio,
  });

export const enviarRelatorio = (identificador: string) =>
  chamarApi(`${BASE}/${encodeURIComponent(identificador)}/enviar`, { method: 'POST' });

export const excluirRelatorio = (identificador: string) =>
  chamarApi(`${BASE}/${encodeURIComponent(identificador)}/excluir`, { method: 'POST' });

/** 2026-10-01 → 01/10/2026. */
export function formatarData(data: string | null): string {
  if (!data) {
    return '';
  }
  const [ano, mes, dia] = data.slice(0, 10).split('-');
  return `${dia}/${mes}/${ano}`;
}

/** 2026-11-03T14:30:00 → 03/11/2026 às 14:30. */
export function formatarDataHora(data: string | null): string {
  if (!data) {
    return '';
  }
  return `${formatarData(data)} às ${data.slice(11, 16)}`;
}

export function periodo(relatorio: Pick<RelatorioResumo, 'inicio' | 'fim'>): string {
  return `${formatarData(relatorio.inicio)} a ${formatarData(relatorio.fim)}`;
}

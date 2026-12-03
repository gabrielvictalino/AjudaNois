import { queryOptions } from '@tanstack/react-query';
import { chamarApi, type IAgregadoAutorizacoes } from '../../d5';

/** F08 - Certificados de monitoria: chamadas ao backend. */

const BASE = '/backend/certificacao/certificado';
export const AGREGADO = 'certificado';

export type SituacaoCertificado = 'AGUARDANDO_AVAL' | 'DISPONIVEL' | 'RECUSADO' | 'CANCELADO';

export interface AutorizacoesCertificado extends IAgregadoAutorizacoes {
  gerar: boolean;
  aprovar: boolean;
  recusar: boolean;
  reabrir: boolean;
  reemitir: boolean;
  cancelar: boolean;
  baixar: boolean;
  verHistorico: boolean;
}

export interface CertificadoResumo {
  identificador: string;
  codigo: string | null;
  monitor: string;
  monitorNome: string;
  materia: string;
  semestre: string;
  situacao: SituacaoCertificado;
  /** 0 = sem horas complementares; vazio enquanto não foi aprovado. */
  horas: number | null;
  emitidoEm: string | null;
  versao: number;
}

export type TipoEvento =
  'GERACAO' | 'APROVACAO' | 'RECUSA' | 'REABERTURA' | 'REEMISSAO' | 'CANCELAMENTO';

export interface EventoCertificado {
  tipo: TipoEvento;
  data: string;
  responsavel: string;
}

export interface PreviaAval {
  horasPrevistas: number;
  monitoriasComHorasUsadas: number;
  limiteMonitorias: number;
}

export interface CertificadoDetalhes extends CertificadoResumo {
  salas: string[];
  assinaturaNome: string | null;
  assinaturaCargo: string | null;
  aprovadoPor: string | null;
  observacao: string | null;
  justificativaRecusa: string | null;
  previaAval: PreviaAval | null;
  historico: EventoCertificado[];
  autorizacoes: AutorizacoesCertificado;
}

export interface ResumoHoras {
  monitoriasComHorasUsadas: number;
  limiteMonitorias: number;
  totalHoras: number;
}

export interface Verificacao {
  codigo: string;
  resultado: 'VALIDO' | 'CANCELADO' | 'INEXISTENTE';
  monitor: string | null;
  materia: string | null;
  semestre: string | null;
  horas: number | null;
  emitidoEm: string | null;
}

export interface Pesquisa {
  situacao?: SituacaoCertificado;
  semestre?: string;
  monitor?: string;
}

interface ResultadoPesquisa {
  resultado: { projecoes: CertificadoResumo[]; total: number };
}

export const chaveCertificados = ['certificado'] as const;

export const CAMINHO_PESQUISA = '/certificacao/certificado/pesquisa';
export const CAMINHO_GERACAO = '/certificacao/certificado/geracao';
export const CAMINHO_VERIFICACAO = '/certificacao/certificado/verificacao';

export function caminhoCertificado(
  identificador: string,
  recurso: 'visualizacao' | 'aprovacao' | 'recusa',
) {
  return `/certificacao/certificado/${encodeURIComponent(identificador)}/${recurso}`;
}

/** O PDF do certificado, aberto pelo navegador (RN014). */
export function caminhoPdf(identificador: string) {
  return `${BASE}/${encodeURIComponent(identificador)}/pdf`;
}

export function consultaCertificados(pesquisa: Pesquisa = {}) {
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
    queryKey: [...chaveCertificados, 'pesquisa', pesquisa],
    queryFn: async () =>
      (await chamarApi<ResultadoPesquisa>(`${BASE}/pesquisa?${parametros}`)).resultado.projecoes,
  });
}

export const consultaResumo = queryOptions({
  queryKey: [...chaveCertificados, 'resumo'],
  queryFn: () => chamarApi<ResumoHoras>(`${BASE}/resumo`),
});

export function consultaCertificado(identificador: string) {
  return queryOptions({
    queryKey: [...chaveCertificados, 'visualizacao', identificador],
    queryFn: () =>
      chamarApi<CertificadoDetalhes>(`${BASE}/${encodeURIComponent(identificador)}/visualizacao`),
  });
}

export function consultaVerificacao(codigo: string) {
  return queryOptions({
    queryKey: [...chaveCertificados, 'verificacao', codigo],
    queryFn: () =>
      chamarApi<Verificacao>(`${BASE}/verificacao?codigo=${encodeURIComponent(codigo)}`),
  });
}

export const gerarCertificados = (semestre: string) =>
  chamarApi<{ gerados: number }>(`${BASE}/gerar?semestre=${encodeURIComponent(semestre)}`, {
    method: 'POST',
  });

export const aprovarCertificado = (identificador: string, observacao: string) =>
  chamarApi(`${BASE}/${encodeURIComponent(identificador)}/aprovar`, {
    method: 'POST',
    corpo: { observacao },
  });

export const recusarCertificado = (identificador: string, justificativa: string) =>
  chamarApi(`${BASE}/${encodeURIComponent(identificador)}/recusar`, {
    method: 'POST',
    corpo: { justificativa },
  });

export const reabrirCertificado = (identificador: string) =>
  chamarApi(`${BASE}/${encodeURIComponent(identificador)}/reabrir`, { method: 'POST' });

export const reemitirCertificado = (identificador: string) =>
  chamarApi<{ identificador: string }>(`${BASE}/${encodeURIComponent(identificador)}/reemitir`, {
    method: 'POST',
  });

export const cancelarCertificado = (identificador: string) =>
  chamarApi(`${BASE}/${encodeURIComponent(identificador)}/cancelar`, { method: 'POST' });

/** 2027-01-05 → 05/01/2027. */
export function formatarData(data: string | null): string {
  if (!data) {
    return '';
  }
  const [ano, mes, dia] = data.slice(0, 10).split('-');
  return `${dia}/${mes}/${ano}`;
}

/** 2027-01-05T14:30:00 → 05/01/2027 às 14:30. */
export function formatarDataHora(data: string): string {
  return `${formatarData(data)} às ${data.slice(11, 16)}`;
}

/** RN005: as horas, ou a indicação de que não há horas. */
export function textoHoras(horas: number | null): string {
  if (horas === null) {
    return '';
  }
  return horas > 0 ? `${horas} horas` : 'Sem horas complementares: limite de monitorias atingido';
}

/** O semestre em que a data cai: 1º de janeiro a 31 de julho é o 1; o resto, o 2. */
export function semestreDe(data: Date): string {
  return `${data.getFullYear()}.${data.getMonth() < 7 ? 1 : 2}`;
}

/** O último semestre que já terminou, sugerido na geração (RN006). */
export function ultimoSemestreTerminado(hoje: Date = new Date()): string {
  const ano = hoje.getFullYear();
  const mes = hoje.getMonth() + 1;
  const dia = hoje.getDate();
  if (mes === 12 && dia === 31) return `${ano}.2`;
  if (mes > 7 || (mes === 7 && dia === 31)) return `${ano}.1`;
  return `${ano - 1}.2`;
}

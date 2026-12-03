import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../d5';

/** EX01 - Notificações por e-mail: caixa de saída simulada e aceite de quem está logado. */

const BASE = '/backend/comunicacao/notificacao';
const PREFERENCIA = '/backend/comunicacao/preferencia-notificacao';

/** Linha da caixa de saída (projeção). */
export interface NotificacaoResumo {
  identificador: string;
  destinatario: string;
  assunto: string;
  link: string;
  enviadaEm: string;
}

/** Um e-mail da caixa de saída, como o backend o devolve. */
export interface Notificacao extends NotificacaoResumo {
  texto: string;
}

export interface Preferencia {
  /** `null` enquanto a pessoa não aceitou. */
  aceiteEm: string | null;
}

interface ResultadoPesquisa {
  resultado: { projecoes: NotificacaoResumo[]; total: number };
}

interface RecursoAgregado {
  agregado: Notificacao;
}

export const chaveNotificacoes = ['notificacao'] as const;

export function consultaCaixaSaida(termo = '') {
  const parametros = new URLSearchParams({
    ordenacao: 'ENVIADA_EM',
    descendente: 'true',
    tamanhoPagina: '200',
  });
  if (termo) {
    parametros.set('termo', termo);
  }
  return queryOptions({
    queryKey: [...chaveNotificacoes, 'caixa-de-saida', termo],
    queryFn: async () =>
      (await chamarApi<ResultadoPesquisa>(`${BASE}/pesquisa?${parametros}`)).resultado.projecoes,
  });
}

export function consultaNotificacao(identificador: string) {
  return queryOptions({
    queryKey: [...chaveNotificacoes, 'email', identificador],
    queryFn: async () =>
      (await chamarApi<RecursoAgregado>(`${BASE}/${identificador}/alteracao`)).agregado,
  });
}

/** O aceite é de quem está logado: a chave leva o usuário para não mostrar o de outra sessão. */
export function consultaPreferencia(usuario: string | null) {
  return queryOptions({
    queryKey: [...chaveNotificacoes, 'preferencia', usuario],
    queryFn: () => chamarApi<Preferencia>(PREFERENCIA),
  });
}

export function aceitarNotificacoes() {
  return chamarApi<Preferencia>(`${PREFERENCIA}/aceitar`, { method: 'POST' });
}

export function enviarEmailTeste() {
  return chamarApi(`${BASE}/enviar-teste`, { method: 'POST' });
}

export function formatarDataHora(valor: string) {
  return new Date(valor).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

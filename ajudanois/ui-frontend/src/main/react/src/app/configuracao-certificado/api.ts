import { queryOptions } from '@tanstack/react-query';
import { chamarApi, type IAgregadoAutorizacoes } from '../../d5';

/** F08 - Configurações de certificado: a assinatura e as horas, únicas no sistema. */

const ASSINATURA = '/backend/certificacao/assinatura';
const HORAS = '/backend/certificacao/configuracao-horas';
export const AGREGADO_ASSINATURA = 'assinatura';

export const CAMINHO_CONFIGURACOES = '/certificacao/configuracao/visualizacao';
export const CAMINHO_INCLUSAO_ASSINATURA = '/certificacao/assinatura/inclusao';

export function caminhoAssinatura(identificador: string, recurso: 'alteracao' | 'exclusao') {
  return `/certificacao/assinatura/${encodeURIComponent(identificador)}/${recurso}`;
}

export function caminhoHoras(identificador: string) {
  return `/certificacao/configuracao-horas/${encodeURIComponent(identificador)}/alteracao`;
}

export interface ImagemAssinatura {
  tipo: 'image/png' | 'image/jpeg';
  /** O conteúdo em base64. */
  conteudo: string;
}

/** RN001: quem assina é sempre o coordenador. */
export const CARGO = 'Coordenador';

/** O que a coordenação preenche. */
export interface DadosAssinatura {
  identificador?: string | null;
  nome: string;
  imagem: ImagemAssinatura | null;
}

export interface Assinatura extends DadosAssinatura {
  cargo: string;
}

export interface AutorizacoesAssinatura extends IAgregadoAutorizacoes {
  removerImagem: boolean;
}

export interface ConfiguracaoHoras {
  identificador?: string | null;
  horasPorMonitoria: number;
  monitoriasComHoras: number;
}

interface Atual<T, A> {
  agregado: T | null;
  autorizacoes: A;
}

export const chaveConfiguracoes = ['configuracao-certificado'] as const;

export const consultaAssinatura = queryOptions({
  queryKey: [...chaveConfiguracoes, 'assinatura'],
  queryFn: () => chamarApi<Atual<Assinatura, AutorizacoesAssinatura>>(`${ASSINATURA}/atual`),
});

export const consultaHoras = queryOptions({
  queryKey: [...chaveConfiguracoes, 'horas'],
  queryFn: () => chamarApi<Atual<ConfiguracaoHoras, IAgregadoAutorizacoes>>(`${HORAS}/atual`),
});

export const incluirAssinatura = (assinatura: DadosAssinatura) =>
  chamarApi(`${ASSINATURA}/incluir`, { method: 'POST', corpo: assinatura });

export const alterarAssinatura = (identificador: string, assinatura: DadosAssinatura) =>
  chamarApi(`${ASSINATURA}/${encodeURIComponent(identificador)}/alterar`, {
    method: 'POST',
    corpo: { ...assinatura, identificador },
  });

export const removerImagem = (identificador: string) =>
  chamarApi(`${ASSINATURA}/${encodeURIComponent(identificador)}/remover-imagem`, {
    method: 'POST',
  });

export const excluirAssinatura = (identificador: string) =>
  chamarApi(`${ASSINATURA}/${encodeURIComponent(identificador)}/excluir`, { method: 'POST' });

export const alterarHoras = (identificador: string, configuracao: ConfiguracaoHoras) =>
  chamarApi(`${HORAS}/${encodeURIComponent(identificador)}/alterar`, {
    method: 'POST',
    corpo: { ...configuracao, identificador },
  });

/** A imagem pronta para o `src` de um `<img>`. */
export function enderecoImagem(imagem: ImagemAssinatura): string {
  return `data:${imagem.tipo};base64,${imagem.conteudo}`;
}

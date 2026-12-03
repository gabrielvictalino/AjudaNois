import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../d5';
import type { TipoSistema } from '../tipo-postagem/api';

/** F06 - Publicação de postagens: chamadas ao backend do mural da sala. */

const BASE = '/backend/sala/postagem';

export const caminhoMural = (sala: string) => `/sala/postagem/pesquisa?sala=${encodeURIComponent(sala)}`;
export const caminhoNovaPostagem = (sala: string) =>
  `/sala/postagem/inclusao?sala=${encodeURIComponent(sala)}`;
export const caminhoPostagem = (id: string, recurso: string) =>
  `/sala/postagem/${encodeURIComponent(id)}/${recurso}`;
export const urlAnexo = (id: string) => `${BASE}/${encodeURIComponent(id)}/anexo`;

/** Tipos que o mural não publica: vêm das páginas de atividades, presença e avaliações. */
export const MODELOS_RESERVADOS: TipoSistema[] = ['ATIVIDADE', 'CHAMADA', 'AVALIACAO'];

/** Postagem como aparece no mural (projeção). */
export interface PostagemResumo {
  identificador: string;
  sala: string;
  tipo: string;
  tipoNome: string;
  tipoCor: string;
  tipoCorTexto: string;
  tipoExcluido: boolean;
  modelo: TipoSistema;
  autor: string;
  autorNome: string;
  titulo: string;
  publicadaEm: string;
  editadaEm: string | null;
  texto: string | null;
  link: string | null;
  anexoNome: string | null;
  anexoTamanho: number | null;
  aulaData: string | null;
  aulaHorario: string | null;
  aulaLink: string | null;
  unidade: string | null;
  urgente: boolean;
  fixado: boolean;
  destinatarios: number;
  leituras: number;
  lidoPorMim: boolean;
}

export interface AutorizacoesPostagem {
  incluir: boolean;
  buscar: boolean;
  alterar: boolean;
  excluir: boolean;
  fixar: boolean;
  desafixar: boolean;
  marcarComoLido: boolean;
  verLeituras: boolean;
}

export interface Pessoa {
  email: string;
  nome: string;
}

export interface PostagemVisualizacao {
  postagem: PostagemResumo;
  autorizacoes: AutorizacoesPostagem;
  destinatarios: Pessoa[];
  leitores: Pessoa[];
}

export interface Anexo {
  nome: string;
  tipoConteudo: string;
  /** Conteúdo em Base64. */
  conteudo: string;
}

/** O agregado, como o backend o recebe e o devolve. */
export interface Postagem {
  identificador?: string | null;
  sala: string;
  tipo: string;
  modelo: TipoSistema;
  autor: string;
  titulo: string;
  publicadaEm: string;
  editadaEm?: string | null;
  texto: string | null;
  link: string | null;
  anexo: Anexo | null;
  aula: { data: string; horarioInicio: string; linkExterno: string } | null;
  comunicado: {
    destinatarios: string[];
    urgente: boolean;
    fixado: boolean;
    leituras: { leitor: string; lidaEm: string }[];
  } | null;
  unidade: string | null;
}

interface ResultadoPesquisa {
  resultado: { projecoes: PostagemResumo[]; total: number };
}

interface RecursoAgregado {
  agregado: Postagem;
  autorizacoes: AutorizacoesPostagem;
}

export const chavePostagens = ['postagem'] as const;

export function consultaMural(sala: string, tipo?: string) {
  const parametros = new URLSearchParams({ sala, tamanhoPagina: '1000' });
  if (tipo) {
    parametros.set('tipo', tipo);
  }
  return queryOptions({
    queryKey: [...chavePostagens, 'mural', sala, tipo ?? ''],
    queryFn: async () =>
      (await chamarApi<ResultadoPesquisa>(`${BASE}/pesquisa?${parametros}`)).resultado.projecoes,
  });
}

export function consultaPostagem(id: string) {
  return queryOptions({
    queryKey: [...chavePostagens, 'visualizacao', id],
    queryFn: () =>
      chamarApi<PostagemVisualizacao>(`${BASE}/${encodeURIComponent(id)}/visualizacao`),
  });
}

export function consultaAlteracao(id: string) {
  return queryOptions({
    queryKey: [...chavePostagens, 'alteracao', id],
    queryFn: () => chamarApi<RecursoAgregado>(`${BASE}/${encodeURIComponent(id)}/alteracao`),
  });
}

const acao = (id: string, nome: string, corpo?: unknown) =>
  chamarApi(`${BASE}/${encodeURIComponent(id)}/${nome}`, { method: 'POST', corpo });

export const incluirPostagem = (postagem: Postagem) =>
  chamarApi(`${BASE}/incluir`, { method: 'POST', corpo: postagem });
export const alterarPostagem = (id: string, postagem: Postagem) => acao(id, 'alterar', postagem);
export const excluirPostagem = (id: string) => acao(id, 'excluir');
export const fixarPostagem = (id: string, fixar: boolean) => acao(id, fixar ? 'fixar' : 'desafixar');
export const marcarComoLido = (id: string) => acao(id, 'marcar-como-lido');

/** Data e hora locais no formato que o backend lê (sem fuso). */
export function agoraLocal(): string {
  const agora = new Date();
  const dois = (n: number) => String(n).padStart(2, '0');
  return `${agora.getFullYear()}-${dois(agora.getMonth() + 1)}-${dois(agora.getDate())}T${dois(
    agora.getHours(),
  )}:${dois(agora.getMinutes())}:${dois(agora.getSeconds())}`;
}

export function formatarDataHora(valor: string | null): string {
  if (!valor) {
    return '—';
  }
  const [data, hora = ''] = valor.split('T');
  const [ano, mes, dia] = data!.split('-');
  return `${dia}/${mes}/${ano}${hora ? ` às ${hora.slice(0, 5)}` : ''}`;
}

export function formatarTamanho(bytes: number | null): string {
  if (bytes === null) {
    return '';
  }
  if (bytes < 1024 * 1024) {
    return `${Math.max(1, Math.round(bytes / 1024))} KB`;
  }
  return `${(bytes / (1024 * 1024)).toFixed(1).replace('.', ',')} MB`;
}

export const TAMANHO_MAXIMO_ANEXO = 10 * 1024 * 1024;

/** Lê o arquivo escolhido e o devolve com o conteúdo em Base64, como o backend recebe. */
export function lerArquivo(arquivo: File): Promise<Anexo> {
  return new Promise((resolver, rejeitar) => {
    const leitor = new FileReader();
    leitor.onload = () => {
      const resultado = String(leitor.result);
      resolver({
        nome: arquivo.name,
        tipoConteudo: arquivo.type || 'application/octet-stream',
        conteudo: resultado.slice(resultado.indexOf(',') + 1),
      });
    };
    leitor.onerror = () => rejeitar(new Error('Não foi possível ler o arquivo.'));
    leitor.readAsDataURL(arquivo);
  });
}

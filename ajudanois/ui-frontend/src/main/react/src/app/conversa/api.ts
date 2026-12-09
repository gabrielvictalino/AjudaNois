import { queryOptions } from '@tanstack/react-query';
import { comAba, chamarApi } from '../../d5';

/** F07 - Canal de comunicação: chamadas ao backend. */

const BASE = '/backend/comunicacao/conversa';
const BASE_MENSAGEM = '/backend/comunicacao/mensagem';
export const CAMINHO_CONVERSAS = '/comunicacao/conversa/pesquisa';
export const CAMINHO_NOVA_CONVERSA = '/comunicacao/conversa/inclusao';
/** Tamanho máximo do texto (RN005). */
export const TEXTO_MAXIMO = 2000;
/** Tamanho máximo do anexo: 10 MB (RN005). */
export const ANEXO_MAXIMO = 10 * 1024 * 1024;

export const caminhoConversa = (id: string, mensagem?: string) =>
  `/comunicacao/conversa/${encodeURIComponent(id)}/visualizacao${mensagem ? `#mensagem-${mensagem}` : ''}`;
export const caminhoEdicao = (id: string) =>
  `/comunicacao/mensagem/${encodeURIComponent(id)}/alteracao`;
export const caminhoChatSala = (sala: string) =>
  `/comunicacao/chat-sala/visualizacao?sala=${encodeURIComponent(sala)}`;
export const caminhoAnexo = (mensagem: string) =>
  comAba(`${BASE_MENSAGEM}/${encodeURIComponent(mensagem)}/anexo`);

export type TipoConversa = 'INDIVIDUAL' | 'COMENTARIOS' | 'CHAT_DA_SALA';
export type SituacaoMensagem = 'VISIVEL' | 'APAGADA' | 'OCULTADA';
export type SituacaoSala = 'ATIVA' | 'ARQUIVADA' | 'EXCLUIDA';

export interface Pessoa {
  email: string;
  nome: string;
}

export interface ConversaResumo {
  identificador: string;
  tipo: TipoConversa;
  sala: string | null;
  salaNome: string | null;
  outraPessoa: Pessoa | null;
  naoLidas: number;
  ultimaMensagemEm: string | null;
}

export interface SalaParticipantes {
  sala: string;
  nome: string;
  professores: Pessoa[];
  monitores: Pessoa[];
  alunos: Pessoa[];
}

export interface Anexo {
  nome: string;
  tipoConteudo: string;
  tamanhoEmBytes: number;
  temPrevia: boolean;
}

export interface Mensagem {
  identificador: string;
  autor: Pessoa;
  minha: boolean;
  texto: string | null;
  anexo: Anexo | null;
  resposta: {
    identificador: string;
    autor: Pessoa;
    trecho: string;
    situacao: SituacaoMensagem;
  } | null;
  enviadaEm: string;
  editadaEm: string | null;
  situacao: SituacaoMensagem;
  leituras: { leitor: Pessoa; lidaEm: string }[];
  podeResponder: boolean;
  podeEditar: boolean;
  podeExcluir: boolean;
  podeOcultar: boolean;
}

export interface AutorizacoesConversa {
  incluir: boolean;
  buscar: boolean;
  alterar: boolean;
  excluir: boolean;
  enviar: boolean;
  moderar: boolean;
}

export interface Conversa {
  identificador: string;
  tipo: TipoConversa;
  outraPessoa: Pessoa | null;
  sala: string | null;
  salaNome: string | null;
  salaSituacao: SituacaoSala | null;
  mensagens: Mensagem[];
  primeiraNaoLida: string | null;
  autorizacoes: AutorizacoesConversa;
}

export interface MensagemEdicao {
  identificador: string;
  conversa: string;
  texto: string | null;
  anexo: Anexo | null;
}

export interface AnexoEnviado {
  nome: string;
  tipoConteudo: string;
  conteudo: string;
}

export const chaveConversas = ['conversa'] as const;

export function consultaConversas(filtro: { tipo?: TipoConversa; naoLidas?: boolean } = {}) {
  const parametros = new URLSearchParams({ tamanhoPagina: '1000' });
  if (filtro.tipo) parametros.set('tipo', filtro.tipo);
  if (filtro.naoLidas) parametros.set('naoLidas', 'true');
  return queryOptions({
    queryKey: [...chaveConversas, 'pesquisa', filtro],
    queryFn: async () =>
      (
        await chamarApi<{ resultado: { projecoes: ConversaResumo[] } }>(
          `${BASE}/pesquisa?${parametros}`,
        )
      ).resultado.projecoes,
  });
}

export function consultaParticipantes() {
  return queryOptions({
    queryKey: [...chaveConversas, 'inclusao'],
    queryFn: () => chamarApi<SalaParticipantes[]>(`${BASE}/inclusao`),
  });
}

export function consultaConversa(id: string) {
  return queryOptions({
    queryKey: [...chaveConversas, 'visualizacao', id],
    queryFn: () => chamarApi<Conversa>(`${BASE}/${encodeURIComponent(id)}/visualizacao`),
  });
}

export function consultaChatSala(sala: string) {
  return queryOptions({
    queryKey: [...chaveConversas, 'chat-sala', sala],
    queryFn: () =>
      chamarApi<Conversa>(
        `/backend/comunicacao/chat-sala/visualizacao?sala=${encodeURIComponent(sala)}`,
      ),
  });
}

/** RN003: os comentários de uma postagem do mural (F06). */
export function consultaComentariosPostagem(sala: string, postagem: string) {
  const parametros = new URLSearchParams({ sala, postagem });
  return queryOptions({
    queryKey: [...chaveConversas, 'comentarios', postagem],
    queryFn: () =>
      chamarApi<Conversa>(`/backend/comunicacao/comentario-postagem/visualizacao?${parametros}`),
  });
}

export function consultaMensagem(id: string) {
  return queryOptions({
    queryKey: [...chaveConversas, 'mensagem', id],
    queryFn: async () =>
      await chamarApi<{ agregado: MensagemEdicao; autorizacoes: { alterar: boolean } }>(
        `${BASE_MENSAGEM}/${encodeURIComponent(id)}/alteracao`,
      ),
  });
}

export const iniciarConversa = (pessoa: string) =>
  chamarApi<{ identificador: string }>(`${BASE}/iniciar`, { method: 'POST', corpo: { pessoa } });

export const enviarMensagem = (
  conversa: string,
  dados: { texto: string; anexo: AnexoEnviado | null; respostaA: string | null },
) => chamarApi(`${BASE}/${encodeURIComponent(conversa)}/enviar`, { method: 'POST', corpo: dados });

export const marcarComoLida = (conversa: string) =>
  chamarApi(`${BASE}/${encodeURIComponent(conversa)}/marcar-como-lida`, { method: 'POST' });

export const editarMensagem = (
  id: string,
  dados: {
    texto: string;
    manterAnexo: boolean;
    anexoNome?: string;
    anexoTipo?: string;
    anexoConteudo?: string;
  },
) =>
  chamarApi(`${BASE_MENSAGEM}/${encodeURIComponent(id)}/editar`, { method: 'POST', corpo: dados });

export const excluirMensagem = (id: string) =>
  chamarApi(`${BASE_MENSAGEM}/${encodeURIComponent(id)}/excluir`, { method: 'POST' });

export const ocultarMensagem = (id: string) =>
  chamarApi(`${BASE_MENSAGEM}/${encodeURIComponent(id)}/ocultar`, { method: 'POST' });

/** Lê o arquivo escolhido e o prepara para o envio, com o conteúdo em Base64. */
export function lerArquivo(arquivo: File): Promise<AnexoEnviado> {
  return new Promise((resolve, reject) => {
    const leitor = new FileReader();
    leitor.onload = () => {
      const resultado = String(leitor.result);
      resolve({
        nome: arquivo.name,
        tipoConteudo: arquivo.type,
        conteudo: resultado.slice(resultado.indexOf(',') + 1),
      });
    };
    leitor.onerror = () => reject(new Error('Não foi possível ler o arquivo.'));
    leitor.readAsDataURL(arquivo);
  });
}

export function formatarMomento(data: string): string {
  return new Date(data).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

export function formatarTamanho(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${Math.round(bytes / 1024)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1).replace('.', ',')} MB`;
}

export function iniciais(nome: string): string {
  const partes = nome
    .replace(/@.*/, '')
    .split(/[\s._-]+/)
    .filter(Boolean);
  return (
    (partes[0]?.[0] ?? '?') + (partes.length > 1 ? partes[partes.length - 1]![0] : '')
  ).toUpperCase();
}

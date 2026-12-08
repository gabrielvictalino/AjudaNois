import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../d5';

/** F13 - Avaliação: chamadas ao backend. */

const BASE = '/backend/sala';
export const CAMINHO_MINHAS = '/sala/avaliacao/minhas';

export const caminhoAvaliacoes = (sala?: string) =>
  sala ? `/sala/avaliacao/pesquisa?sala=${encodeURIComponent(sala)}` : '/sala/avaliacao/pesquisa';
export const caminhoAvaliar = (sala: string) =>
  `/sala/avaliacao-avulsa/inclusao?sala=${encodeURIComponent(sala)}`;
export const caminhoPostar = (sala: string) =>
  `/sala/avaliacao-postada/inclusao?sala=${encodeURIComponent(sala)}`;
export const caminhoAcompanhamento = (id: string) =>
  `/sala/avaliacao-postada/${encodeURIComponent(id)}/visualizacao`;
export const caminhoResposta = (id: string) =>
  `/sala/avaliacao-postada/${encodeURIComponent(id)}/resposta`;
export const caminhoAlteracaoAvulsa = (id: string) =>
  `/sala/avaliacao-avulsa/${encodeURIComponent(id)}/alteracao`;
export const caminhoExclusaoAvulsa = (id: string) =>
  `/sala/avaliacao-avulsa/${encodeURIComponent(id)}/exclusao`;

export const TEXTO_TAMANHO = 1000;
export const AUTOR_ANONIMO = 'Aluno anônimo';

export type SituacaoAvaliacao = 'ENVIADA' | 'EDITADA' | 'EXCLUIDA';
export type SituacaoPostada = 'ABERTA' | 'ENCERRADA';
export type TipoAvaliacao = 'AVULSA' | 'RESPOSTA';

export interface Pessoa {
  email: string;
  nome: string;
}

/** Avaliação como quem lê a vê: sempre de "Aluno anônimo"; a excluída vem sem texto nem nota. */
export interface AvaliacaoLida {
  tipo: TipoAvaliacao;
  sala: string;
  salaNome: string;
  monitor: Pessoa;
  autor: string;
  texto: string;
  estrelas: number | null;
  enviadaEm: string;
  situacao: SituacaoAvaliacao;
  alteradaEm: string | null;
}

export interface MediaLida {
  monitor: Pessoa;
  media: number | null;
  respostas: number;
}

export interface PostadaResumo {
  identificador: string;
  sala: string;
  salaNome: string;
  titulo: string;
  postadaEm: string;
  prazo: string;
  situacao: SituacaoPostada;
  respondentes: number;
  alunosAtivos: number;
  medias: MediaLida[];
}

export interface AvaliacoesLidas {
  sala: string | null;
  salaNome: string | null;
  avulsas: AvaliacaoLida[];
  postadas: PostadaResumo[];
  podePostar: boolean;
}

export interface Acompanhamento {
  resumo: PostadaResumo;
  instrucoes: string | null;
  respostas: AvaliacaoLida[];
}

export interface MinhaAvaliacao {
  tipo: TipoAvaliacao;
  identificador: string;
  sala: string;
  salaNome: string;
  titulo: string | null;
  monitor: Pessoa;
  texto: string;
  estrelas: number | null;
  enviadaEm: string;
  situacao: SituacaoAvaliacao;
  alteradaEm: string | null;
  podeEditar: boolean;
  podeExcluir: boolean;
}

export interface PostadaParaAluno {
  identificador: string;
  titulo: string;
  postadaEm: string;
  prazo: string;
  instrucoes: string | null;
  situacao: SituacaoPostada;
  respondida: boolean;
}

export interface PaginaAvaliar {
  sala: string;
  salaNome: string;
  salaAtiva: boolean;
  alunoDaSala: boolean;
  monitores: Pessoa[];
  proximoEnvio: string | null;
  postada: PostadaParaAluno | null;
}

export interface PaginaPostar {
  sala: string;
  salaNome: string;
  podePostar: boolean;
  motivo: string | null;
}

export interface MinhaResposta {
  monitor: Pessoa;
  estrelas: number;
  texto: string;
  situacao: SituacaoAvaliacao;
  alteradaEm: string | null;
  oculta: boolean;
}

export interface PaginaResposta {
  sala: string;
  salaNome: string;
  avaliacao: PostadaParaAluno;
  monitores: Pessoa[];
  minhasRespostas: MinhaResposta[];
  podeResponder: boolean;
  podeAlterar: boolean;
}

export interface AvaliacaoAvulsa {
  identificador: string;
  sala: string;
  monitor: string;
  texto: string;
  enviadaEm: string;
  situacao: SituacaoAvaliacao;
}

export interface RecursoAvaliacaoAvulsa {
  agregado: AvaliacaoAvulsa;
  autorizacoes: { alterar: boolean; excluir: boolean; ocultar: boolean };
}

export interface Nota {
  monitor: string;
  estrelas: number;
  texto: string;
}

export const chaveAvaliacoes = ['avaliacao'] as const;

export const consultaAvaliacoes = (sala?: string) =>
  queryOptions({
    queryKey: [...chaveAvaliacoes, 'pesquisa', sala ?? ''],
    queryFn: () =>
      chamarApi<AvaliacoesLidas>(
        `${BASE}/avaliacao/pesquisa${sala ? `?sala=${encodeURIComponent(sala)}` : ''}`,
      ),
  });

export const consultaMinhas = queryOptions({
  queryKey: [...chaveAvaliacoes, 'minhas'],
  queryFn: () => chamarApi<MinhaAvaliacao[]>(`${BASE}/avaliacao/minhas`),
});

export const consultaAvaliar = (sala: string) =>
  queryOptions({
    queryKey: [...chaveAvaliacoes, 'avaliar', sala],
    queryFn: () =>
      chamarApi<PaginaAvaliar>(
        `${BASE}/avaliacao-avulsa/inclusao?sala=${encodeURIComponent(sala)}`,
      ),
  });

export const consultaAvaliacaoAvulsa = (id: string, operacao: 'alteracao' | 'exclusao') =>
  queryOptions({
    queryKey: [...chaveAvaliacoes, 'avulsa', id, operacao],
    queryFn: () =>
      chamarApi<RecursoAvaliacaoAvulsa>(
        `${BASE}/avaliacao-avulsa/${encodeURIComponent(id)}/${operacao}`,
      ),
  });

export const consultaPostar = (sala: string) =>
  queryOptions({
    queryKey: [...chaveAvaliacoes, 'postar', sala],
    queryFn: () =>
      chamarApi<PaginaPostar>(
        `${BASE}/avaliacao-postada/inclusao?sala=${encodeURIComponent(sala)}`,
      ),
  });

export const consultaAcompanhamento = (id: string) =>
  queryOptions({
    queryKey: [...chaveAvaliacoes, 'acompanhamento', id],
    queryFn: () =>
      chamarApi<Acompanhamento>(`${BASE}/avaliacao-postada/${encodeURIComponent(id)}/visualizacao`),
  });

export const consultaResposta = (id: string) =>
  queryOptions({
    queryKey: [...chaveAvaliacoes, 'resposta', id],
    queryFn: () =>
      chamarApi<PaginaResposta>(`${BASE}/avaliacao-postada/${encodeURIComponent(id)}/resposta`),
  });

const postar = (caminho: string, corpo?: unknown) =>
  chamarApi(`${BASE}/${caminho}`, { method: 'POST', corpo });

export const enviarAvaliacao = (sala: string, monitor: string, texto: string) =>
  postar('avaliacao-avulsa/enviar', { sala, monitor, texto });
export const editarAvaliacao = (id: string, texto: string) =>
  postar(`avaliacao-avulsa/${encodeURIComponent(id)}/editar`, { texto });
export const excluirAvaliacao = (id: string) =>
  postar(`avaliacao-avulsa/${encodeURIComponent(id)}/excluir`);
export const ocultarAvaliacao = (id: string) =>
  postar(`avaliacao-avulsa/${encodeURIComponent(id)}/ocultar`);

export const postarAvaliacao = (dados: {
  sala: string;
  titulo: string;
  prazo: string;
  instrucoes: string | null;
}) =>
  chamarApi<{ identificador: string }>(`${BASE}/avaliacao-postada/postar`, {
    method: 'POST',
    corpo: dados,
  });
export const responderAvaliacao = (id: string, notas: Nota[]) =>
  postar(`avaliacao-postada/${encodeURIComponent(id)}/responder`, { notas });
export const editarResposta = (id: string, nota: Nota) =>
  postar(`avaliacao-postada/${encodeURIComponent(id)}/editar-resposta`, nota);
export const excluirResposta = (id: string, monitor: string) =>
  postar(`avaliacao-postada/${encodeURIComponent(id)}/excluir-resposta`, { monitor });
export const ocultarResposta = (id: string, monitor: string) =>
  postar(`avaliacao-postada/${encodeURIComponent(id)}/ocultar-resposta`, { monitor });

export function formatarData(data: string | null): string {
  if (!data) {
    return '—';
  }
  const [ano, mes, dia] = data.slice(0, 10).split('-');
  return `${dia}/${mes}/${ano}`;
}

export function formatarDataHora(data: string | null): string {
  if (!data) {
    return '—';
  }
  return `${formatarData(data)} às ${data.slice(11, 16)}`;
}

export function formatarMedia(media: number | null): string {
  return media === null
    ? '—'
    : media.toLocaleString('pt-BR', { minimumFractionDigits: 1, maximumFractionDigits: 1 });
}

/** A avaliação postada da sala como aparece no mural (F06), para o aluno ou para quem a lê. */
export interface AvaliacaoNoMural {
  identificador: string | null;
  titulo: string;
  postadaEm: string;
  prazo: string;
  situacao: SituacaoPostada;
  respondida: boolean;
  respostas: string | null;
  podePostar: boolean;
}

export const consultaAvaliacaoNoMural = (sala: string, aluno: boolean) => {
  const avaliar = consultaAvaliar(sala);
  const avaliacoes = consultaAvaliacoes(sala);
  return queryOptions({
    queryKey: [...chaveAvaliacoes, 'mural', sala, aluno],
    queryFn: async ({ client }): Promise<AvaliacaoNoMural | null> => {
      if (aluno) {
        const { postada } = await client.fetchQuery(avaliar);
        return postada && { ...postada, respostas: null, podePostar: false };
      }
      const { postadas, podePostar } = await client.fetchQuery(avaliacoes);
      const postada = postadas[0];
      if (!postada) {
        return podePostar
          ? {
              identificador: null,
              titulo: '',
              postadaEm: '',
              prazo: '',
              situacao: 'ABERTA',
              respondida: false,
              respostas: null,
              podePostar,
            }
          : null;
      }
      return {
        ...postada,
        respondida: false,
        respostas: `${postada.respondentes} de ${postada.alunosAtivos} alunos responderam`,
        podePostar: false,
      };
    },
  });
};

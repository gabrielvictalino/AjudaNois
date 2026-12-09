import { queryOptions } from '@tanstack/react-query';
import { comAba, chamarApi } from '../../d5';

/** F05 - Gerenciamento de atividades: chamadas ao backend. */

const BASE = '/backend/sala/atividade';
const BASE_ENTREGA = '/backend/sala/entrega';

export const caminhoAtividades = (sala: string) =>
  `/sala/atividade/pesquisa?sala=${encodeURIComponent(sala)}`;
export const caminhoNovaAtividade = (sala: string) =>
  `/sala/atividade/inclusao?sala=${encodeURIComponent(sala)}`;
const caminho = (id: string, pagina: string) =>
  `/sala/atividade/${encodeURIComponent(id)}/${pagina}`;
export const caminhoAtividade = (id: string) => caminho(id, 'visualizacao');
export const caminhoAlteracao = (id: string) => caminho(id, 'alteracao');
export const caminhoExclusao = (id: string) => caminho(id, 'exclusao');
export const caminhoAcompanhamento = (id: string) => caminho(id, 'acompanhamento');
export const caminhoEntregar = (id: string) => caminho(id, 'entrega');
export const caminhoEntrega = (id: string) =>
  `/sala/entrega/${encodeURIComponent(id)}/visualizacao`;
export const caminhoCorrecao = (id: string) => `/sala/entrega/${encodeURIComponent(id)}/correcao`;
export const caminhoArquivo = (entrega: string, questao: number) =>
  comAba(`${BASE_ENTREGA}/${encodeURIComponent(entrega)}/arquivo?questao=${questao}`);

export type TipoQuestao =
  | 'MULTIPLA_ESCOLHA'
  | 'CAIXAS_SELECAO'
  | 'TEXTO_CURTO'
  | 'TEXTO_LONGO'
  | 'ENVIO_PDF';
export type TipoPenalidade = 'NENHUMA' | 'PERCENTUAL_POR_DIA' | 'NOTA_MAXIMA';
export type SituacaoEntrega = 'PENDENTE' | 'AGUARDANDO_CORRECAO' | 'CORRIGIDA' | 'NAO_ENTREGUE';

export const ROTULOS_TIPO: Record<TipoQuestao, string> = {
  MULTIPLA_ESCOLHA: 'Múltipla escolha',
  CAIXAS_SELECAO: 'Caixas de seleção',
  TEXTO_CURTO: 'Texto curto',
  TEXTO_LONGO: 'Texto longo',
  ENVIO_PDF: 'Envio de PDF',
};

export const deMarcar = (tipo: TipoQuestao) =>
  tipo === 'MULTIPLA_ESCOLHA' || tipo === 'CAIXAS_SELECAO';

export interface Pessoa {
  email: string;
  nome: string;
}

export interface RegraAtraso {
  aceita: boolean;
  penalidade: TipoPenalidade;
  percentualPorDia: number | null;
  notaMaxima: number | null;
  prazoFinal: string | null;
}

export interface Nota {
  calculada: number;
  desconto: number;
  valor: number;
  diasAtraso: number;
}

export interface MinhaEntrega {
  identificador: string;
  entregueEm: string;
  atrasada: boolean;
  nota: Nota | null;
}

export interface ResumoAtividade {
  identificador: string;
  titulo: string;
  prazo: string;
  publicadaEm: string;
  quantidadeQuestoes: number;
  totalPontos: number;
  correcaoAutomatica: boolean;
  atraso: RegraAtraso;
  prazoTerminou: boolean;
  recebeEntregas: boolean;
  entregas: number;
  aguardandoCorrecao: number;
  minhaSituacao: SituacaoEntrega | null;
  minhaEntrega: MinhaEntrega | null;
}

export interface AtividadesDaSala {
  sala: string;
  nomeSala: string;
  situacaoSala: 'ATIVA' | 'ARQUIVADA' | 'EXCLUIDA';
  gerencia: boolean;
  podePublicar: boolean;
  alunos: number;
  atividades: ResumoAtividade[];
}

export interface QuestaoDetalhe {
  numero: number;
  enunciado: string;
  tipo: TipoQuestao;
  pontos: number;
  opcoes: string[];
  gabarito: number[];
}

export interface AutorizacoesAtividade {
  incluir: boolean;
  buscar: boolean;
  alterar: boolean;
  excluir: boolean;
  gerenciar: boolean;
  entregar: boolean;
}

export interface AtividadeDetalhes {
  identificador: string;
  sala: string;
  nomeSala: string;
  autor: Pessoa;
  titulo: string;
  instrucoes: string | null;
  prazo: string;
  publicadaEm: string;
  editadaEm: string | null;
  questoes: QuestaoDetalhe[];
  totalPontos: number;
  correcaoAutomatica: boolean;
  atraso: RegraAtraso;
  prazoTerminou: boolean;
  recebeEntregas: boolean;
  possuiEntregas: boolean;
  possuiEntregaAtrasada: boolean;
  minhaSituacao: SituacaoEntrega | null;
  minhaEntrega: MinhaEntrega | null;
  autorizacoes: AutorizacoesAtividade;
}

export interface AtividadeEdicao {
  identificador: string;
  sala: string;
  nomeSala: string;
  titulo: string;
  instrucoes: string | null;
  prazo: string;
  questoes: QuestaoDetalhe[];
  atraso: RegraAtraso;
  questoesBloqueadas: boolean;
  regrasBloqueadas: boolean;
}

export interface AlunoNaAtividade {
  aluno: Pessoa;
  situacao: SituacaoEntrega;
  atrasada: boolean;
  entrega: string | null;
  entregueEm: string | null;
  nota: Nota | null;
  naSala: boolean;
}

export interface AcertoQuestao {
  numero: number;
  enunciado: string;
  acertos: number;
  entregas: number;
  percentual: number | null;
}

export interface AcompanhamentoAtividade {
  identificador: string;
  sala: string;
  nomeSala: string;
  titulo: string;
  prazo: string;
  totalPontos: number;
  alunos: AlunoNaAtividade[];
  entregues: number;
  corrigidas: number;
  media: number | null;
  acertos: AcertoQuestao[];
}

export interface RespostaDetalhe {
  numero: number;
  enunciado: string;
  tipo: TipoQuestao;
  valor: number;
  opcoes: string[];
  gabarito: number[];
  marcadas: number[];
  texto: string | null;
  arquivoNome: string | null;
  arquivoTamanho: number | null;
  pontos: number | null;
}

export interface EntregaDetalhes {
  identificador: string;
  atividade: string;
  tituloAtividade: string;
  sala: string;
  nomeSala: string;
  aluno: Pessoa;
  prazo: string;
  entregueEm: string;
  atrasada: boolean;
  situacao: SituacaoEntrega;
  atraso: RegraAtraso;
  totalPontos: number;
  pontosObtidos: number;
  nota: Nota | null;
  comentario: string | null;
  corrigidaEm: string | null;
  respostas: RespostaDetalhe[];
  autorizacoes: { incluir: boolean; buscar: boolean; corrigir: boolean };
}

/** O que o formulário envia ao publicar e ao editar. */
export interface DadosQuestao {
  enunciado: string;
  tipo: TipoQuestao;
  pontos: number;
  opcoes: string[];
  gabarito: number[];
}

export interface DadosAtividade {
  sala?: string;
  titulo: string;
  instrucoes: string | null;
  prazo: string;
  questoes: DadosQuestao[];
  atraso: RegraAtraso;
}

export interface ArquivoEnviado {
  nome: string;
  tipoConteudo: string;
  conteudo: string;
}

export interface DadosResposta {
  marcadas?: number[];
  texto?: string;
  arquivo?: ArquivoEnviado;
}

export const chaveAtividades = ['atividade'] as const;

export function consultaAtividadesDaSala(sala: string) {
  return queryOptions({
    queryKey: [...chaveAtividades, 'sala', sala],
    queryFn: () => chamarApi<AtividadesDaSala>(`${BASE}/sala?sala=${encodeURIComponent(sala)}`),
  });
}

export function consultaAtividade(id: string) {
  return queryOptions({
    queryKey: [...chaveAtividades, 'visualizacao', id],
    queryFn: () => chamarApi<AtividadeDetalhes>(`${BASE}/${encodeURIComponent(id)}/visualizacao`),
  });
}

export function consultaEdicao(id: string) {
  return queryOptions({
    queryKey: [...chaveAtividades, 'edicao', id],
    queryFn: () => chamarApi<AtividadeEdicao>(`${BASE}/${encodeURIComponent(id)}/edicao`),
  });
}

export function consultaAcompanhamento(id: string) {
  return queryOptions({
    queryKey: [...chaveAtividades, 'acompanhamento', id],
    queryFn: () =>
      chamarApi<AcompanhamentoAtividade>(`${BASE}/${encodeURIComponent(id)}/acompanhamento`),
  });
}

export function consultaEntrega(id: string) {
  return queryOptions({
    queryKey: [...chaveAtividades, 'entrega', id],
    queryFn: () =>
      chamarApi<EntregaDetalhes>(`${BASE_ENTREGA}/${encodeURIComponent(id)}/visualizacao`),
  });
}

const acao = <T = unknown,>(id: string, nome: string, corpo?: unknown) =>
  chamarApi<T>(`${BASE}/${encodeURIComponent(id)}/${nome}`, { method: 'POST', corpo });

export const publicarAtividade = (dados: DadosAtividade) =>
  chamarApi<{ identificador: string }>(`${BASE}/publicar`, { method: 'POST', corpo: dados });
export const editarAtividade = (id: string, dados: DadosAtividade) => acao(id, 'editar', dados);
export const excluirAtividade = (id: string) => acao(id, 'excluir');
export const entregarAtividade = (id: string, respostas: DadosResposta[]) =>
  acao<{ identificador: string }>(id, 'entregar', { respostas });
export const corrigirEntrega = (
  id: string,
  pontos: { questao: number; pontos: number }[],
  comentario: string | null,
) =>
  chamarApi(`${BASE_ENTREGA}/${encodeURIComponent(id)}/corrigir`, {
    method: 'POST',
    corpo: { pontos, comentario },
  });

export function lerPdf(arquivo: File): Promise<ArquivoEnviado> {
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

export function formatarMomento(momento: string | null): string {
  if (!momento) {
    return '—';
  }
  const [ano, mes, dia] = momento.slice(0, 10).split('-');
  return `${dia}/${mes}/${ano} às ${momento.slice(11, 16)}`;
}

export function formatarNumero(valor: number | null | undefined): string {
  if (valor === null || valor === undefined) {
    return '—';
  }
  return Number(valor).toLocaleString('pt-BR', { minimumFractionDigits: 0, maximumFractionDigits: 2 });
}

export function formatarNota(valor: number | null | undefined): string {
  if (valor === null || valor === undefined) {
    return '—';
  }
  return Number(valor).toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

export function formatarTamanho(bytes: number | null): string {
  if (bytes === null) {
    return '';
  }
  return bytes < 1024 * 1024
    ? `${Math.max(1, Math.round(bytes / 1024))} KB`
    : `${(bytes / (1024 * 1024)).toLocaleString('pt-BR', { maximumFractionDigits: 1 })} MB`;
}

/** Regra de atraso em uma frase, como aparece na página e no mural. */
export function descreverAtraso(regra: RegraAtraso): string {
  if (!regra.aceita) {
    return 'Não aceita entrega atrasada';
  }
  const ate = regra.prazoFinal ? ` até ${formatarMomento(regra.prazoFinal)}` : '';
  switch (regra.penalidade) {
    case 'PERCENTUAL_POR_DIA':
      return `Aceita atraso${ate}, com desconto de ${regra.percentualPorDia}% da nota por dia`;
    case 'NOTA_MAXIMA':
      return `Aceita atraso${ate}, com nota máxima ${formatarNota(regra.notaMaxima)}`;
    default:
      return `Aceita atraso${ate}, sem penalidade`;
  }
}

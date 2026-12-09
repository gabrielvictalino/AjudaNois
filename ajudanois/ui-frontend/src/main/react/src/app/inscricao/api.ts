import { queryOptions } from '@tanstack/react-query';
import { comAba, chamarApi } from '../../d5';
import type { PerguntaNumerada, SituacaoProcesso, TipoPergunta } from '../processo-seletivo/api';

/** F03 - Inscrição do aluno nos processos seletivos: chamadas ao backend. */

const BASE = '/backend/selecao/inscricao';
export const AGREGADO = 'inscricao';
export const CAMINHO_PROCESSOS_ABERTOS = '/selecao/inscricao/pesquisa';
export const caminhoFormularioInscricao = (processo: string) =>
  `/selecao/inscricao/formulario?processo=${encodeURIComponent(processo)}`;
export const caminhoMinhaInscricao = (id: string) =>
  `/selecao/inscricao/${encodeURIComponent(id)}/visualizacao`;
/** O PDF de uma resposta, aberto direto pelo navegador (a sessão vai no cookie). */
export const caminhoArquivo = (inscricao: string, pergunta: number) =>
  comAba(`${BASE}/${encodeURIComponent(inscricao)}/arquivo?pergunta=${pergunta}`);

export type SituacaoParaAluno =
  'INSCRITO' | 'AGUARDANDO_RESULTADO' | 'APROVADO' | 'REPROVADO' | 'CANCELADO';

export interface AutorizacoesInscricao {
  incluir: boolean;
  buscar: boolean;
  alterar: boolean;
  excluir: boolean;
  inscrever: boolean;
  cancelar: boolean;
}

export interface MinhaInscricao {
  identificador: string;
  situacao: SituacaoParaAluno;
  ativa: boolean;
}

export interface ProcessoDoAluno {
  identificador: string;
  titulo: string;
  materiaCodigo: string;
  materiaNome: string;
  semestre: string;
  vagas: number;
  inicio: string;
  fim: string;
  notaMinima: number | null;
  situacao: SituacaoProcesso;
  minhaInscricao: MinhaInscricao | null;
}

export interface FormularioInscricao {
  processo: string;
  titulo: string;
  materiaCodigo: string;
  materiaNome: string;
  semestre: string;
  inicio: string;
  fim: string;
  situacao: SituacaoProcesso;
  notaMinima: number | null;
  descricao: string | null;
  versaoFormulario: number;
  perguntas: PerguntaNumerada[];
  historicoValido: boolean;
  media: number | null;
  impedimento: string | null;
  tamanhoMaximoArquivo: number;
}

export interface Inscricao {
  identificador: string;
  processo: string;
  processoTitulo: string;
  materiaCodigo: string;
  materiaNome: string;
  semestre: string;
  processoSituacao: SituacaoProcesso;
  inscritaEm: string;
  situacao: SituacaoParaAluno;
  versaoFormulario: number;
  respostas: { numero: number; enunciado: string; tipo: TipoPergunta; valores: string[] }[];
  salas: string[];
  cancelavel: boolean;
  autorizacoes: AutorizacoesInscricao;
}

export interface Resposta {
  pergunta: number;
  valores: string[];
}

export interface ArquivoEnviado {
  pergunta: number;
  arquivo: File;
}

export const chaveInscricoes = ['inscricao'] as const;

export const consultaProcessosAbertos = (termo = '') =>
  queryOptions({
    queryKey: [...chaveInscricoes, 'processos', termo],
    queryFn: () =>
      chamarApi<ProcessoDoAluno[]>(
        `${BASE}/processos${termo ? `?${new URLSearchParams({ termo })}` : ''}`,
      ),
  });

export const consultaFormularioInscricao = (processo: string) =>
  queryOptions({
    queryKey: [...chaveInscricoes, 'formulario', processo],
    queryFn: () =>
      chamarApi<FormularioInscricao>(
        `${BASE}/formulario?${new URLSearchParams({ processo })}`,
      ),
  });

export const consultaInscricao = (id: string) =>
  queryOptions({
    queryKey: [...chaveInscricoes, 'inscricao', id],
    queryFn: () => chamarApi<Inscricao>(`${BASE}/${encodeURIComponent(id)}/visualizacao`),
  });

function lerBase64(arquivo: File): Promise<string> {
  return new Promise((resolver, rejeitar) => {
    const leitor = new FileReader();
    leitor.onload = () => resolver(String(leitor.result).replace(/^data:[^,]*,/, ''));
    leitor.onerror = () => rejeitar(leitor.error ?? new Error('Não foi possível ler o arquivo.'));
    leitor.readAsDataURL(arquivo);
  });
}

/** Envia as respostas e os PDFs (em Base64, como no envio do histórico). */
export async function inscrever(
  processo: string,
  versaoFormulario: number,
  respostas: Resposta[],
  arquivos: ArquivoEnviado[],
) {
  const enviados = await Promise.all(
    arquivos.map(async ({ pergunta, arquivo }) => ({
      pergunta,
      nome: arquivo.name,
      conteudo: await lerBase64(arquivo),
    })),
  );
  return chamarApi<{ identificador: string }>(`${BASE}/inscrever`, {
    method: 'POST',
    corpo: { processo, versaoFormulario, respostas, arquivos: enviados },
  });
}

export const cancelarInscricao = (id: string) =>
  chamarApi(`${BASE}/${encodeURIComponent(id)}/cancelar`, { method: 'POST' });

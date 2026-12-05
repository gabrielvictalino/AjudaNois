import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../d5';

/** F03 - Executar processo seletivo: chamadas ao backend do histórico acadêmico do aluno. */

const BASE = '/backend/selecao/historico-academico';

export interface Disciplina {
  codigo: string;
  nome: string;
  media: number;
}

/** Um envio do PDF: o semestre, quando foi enviado, o formato reconhecido e as disciplinas aprovadas. */
export interface Envio {
  semestre: string;
  enviadoEm: string;
  formato: string;
  disciplinas: Disciplina[];
}

export interface Historico {
  semestreAtual: string;
  /** Se o histórico confirmado é do semestre atual (RN001). */
  valeNoSemestreAtual: boolean;
  confirmado: Envio | null;
  /** Envio que aguarda a conferência do aluno (RN005). */
  pendente: Envio | null;
}

export const chaveHistorico = ['historico-academico'] as const;

export function consultaHistorico() {
  return queryOptions({
    queryKey: chaveHistorico,
    queryFn: () => chamarApi<Historico>(`${BASE}/visualizacao`),
  });
}

/** Lê o arquivo escolhido e o manda em Base64, como o backend espera. */
export async function enviarHistorico(arquivo: File) {
  const conteudo = await lerBase64(arquivo);
  return chamarApi<Envio>(`${BASE}/enviar`, {
    method: 'POST',
    corpo: { nomeArquivo: arquivo.name, conteudo },
  });
}

/** PDF de teste entregue junto com as telas: histórico de João Ricardo de Moura, matrícula 2024300050. */
export const PDF_TESTE = '/historico-teste.pdf';

export function confirmarHistorico() {
  return chamarApi(`${BASE}/confirmar`, { method: 'POST' });
}

export function descartarHistorico() {
  return chamarApi(`${BASE}/descartar`, { method: 'POST' });
}

function lerBase64(arquivo: File): Promise<string> {
  return new Promise((resolver, rejeitar) => {
    const leitor = new FileReader();
    leitor.onload = () => resolver(String(leitor.result).replace(/^data:[^,]*,/, ''));
    leitor.onerror = () => rejeitar(leitor.error ?? new Error('Não foi possível ler o arquivo.'));
    leitor.readAsDataURL(arquivo);
  });
}

/** Tamanho máximo do PDF, o mesmo do backend. */
export const TAMANHO_MAXIMO = 5 * 1024 * 1024;

export function formatarMedia(media: number): string {
  return media.toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

export function formatarDataHora(data: string): string {
  return new Date(data).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

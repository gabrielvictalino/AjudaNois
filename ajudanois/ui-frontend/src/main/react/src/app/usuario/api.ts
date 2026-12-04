import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../d5';
import type { Papel } from '../navegacao';

/** Chamadas ao backend da F09 - Gerenciamento de usuários. */

const BASE = '/backend/administrativo/usuario';

export type Situacao = 'CONVITE_PENDENTE' | 'ATIVO' | 'REMOVIDO';

export const NOMES_SITUACOES: Record<Situacao, string> = {
  CONVITE_PENDENTE: 'Convite pendente',
  ATIVO: 'Ativo',
  REMOVIDO: 'Removido',
};

export interface UsuarioResumo {
  identificador: string;
  nome: string | null;
  papel: Papel;
  situacao: Situacao;
  matricula: string | null;
}

export interface Pesquisa {
  resultado: { projecoes: UsuarioResumo[]; total: number };
}

export interface Alteracao {
  data: string;
  descricao: string;
  responsavel: string;
}

export interface Usuario {
  email: string;
  papel: Papel;
  situacao: Situacao;
  nome: string | null;
  matricula: string | null;
  materias: string[];
  convite: { codigo: string } | null;
  historico: Alteracao[];
}

export interface Autorizacoes {
  buscar: boolean;
  autorizar: boolean;
  gerenciarConvite: boolean;
  remover: boolean;
  alterarMaterias: boolean;
}

export interface Filtros {
  termo?: string;
  papel?: string;
  situacao?: string;
  indicePagina?: number;
}

export const TAMANHO_PAGINA = 20;

function caminho(email: string, acao: string): string {
  return `${BASE}/${encodeURIComponent(email)}/${acao}`;
}

/** Caminho de uma página da F09 sobre o usuário (`/administrativo/usuario/:id/<recurso>`). */
export function caminhoUsuario(
  email: string,
  recurso: 'visualizacao' | 'historico' | 'materias',
): string {
  return `/administrativo/usuario/${encodeURIComponent(email)}/${recurso}`;
}

export function consultaUsuarios(filtros: Filtros) {
  const parametros = new URLSearchParams({
    ordenacao: 'IDENTIFICADOR',
    tamanhoPagina: String(TAMANHO_PAGINA),
  });
  for (const [chave, valor] of Object.entries(filtros)) {
    if (valor) {
      parametros.set(chave, String(valor));
    }
  }
  return queryOptions({
    queryKey: ['usuarios', filtros],
    queryFn: () => chamarApi<Pesquisa>(`${BASE}/pesquisa?${parametros}`),
  });
}

export function consultaUsuario(email: string) {
  return queryOptions({
    queryKey: ['usuario', email],
    queryFn: () =>
      chamarApi<{ agregado: Usuario; autorizacoes: Autorizacoes }>(caminho(email, 'alteracao')),
  });
}

export interface NovoUsuario {
  email: string;
  papel: Papel;
  nome: string;
  matricula: string | null;
  materias: string[];
}

export function adicionarUsuario(dados: NovoUsuario) {
  return chamarApi(`${BASE}/adicionar`, { method: 'POST', corpo: dados });
}

export function acaoUsuario(
  email: string,
  acao: 'reenviar-convite' | 'cancelar-convite' | 'remover',
) {
  return chamarApi(caminho(email, acao), { method: 'POST' });
}

export function alterarMaterias(email: string, materias: string[]) {
  return chamarApi(caminho(email, 'materias'), { method: 'POST', corpo: materias });
}

export interface PrimeiroAcessoDados {
  email: string;
  codigo: string;
  senha: string;
}

export function concluirPrimeiroAcesso(dados: PrimeiroAcessoDados) {
  return chamarApi('/backend/acesso/primeiro-acesso', { method: 'POST', corpo: dados });
}

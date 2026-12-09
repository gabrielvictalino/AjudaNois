import { queryOptions, useQuery } from '@tanstack/react-query';
import { redirect, type LoaderFunctionArgs } from 'react-router';
import { fixarAba, gerarAba } from './aba';
import { chamarApi, ErroHttp } from './api';
import { chaveAutenticacao, clienteConsultas } from './cliente-consultas';

export interface IAgregadoAutorizacoes {
  incluir: boolean;
  buscar: boolean;
  alterar: boolean;
  excluir: boolean;
}

/**
 * Espelha o JSON devolvido pela subclasse de AutenticacaoControladorAbstrato do backend: o nome do
 * usuário, as authorities (opcional) e, por agregado exposto na UI, um objeto de autorizações
 * (consulte-o com `autorizacoesDe`).
 */
export interface Usuario {
  usuario: string;
  autorizacoes?: string[];
  [agregado: string]: unknown;
}

function cabecalhoBasic(usuario: string, senha: string): string {
  // btoa só aceita Latin-1; passar por UTF-8 evita falhar com acentos na senha.
  const bytes = new TextEncoder().encode(`${usuario}:${senha}`);
  return `Basic ${btoa(String.fromCharCode(...bytes))}`;
}

export function mensagemErroAutenticacao(erro: unknown): string {
  return erro instanceof ErroHttp && erro.status === 401
    ? 'Usuário ou senha inválidos.'
    : 'Não foi possível entrar. Tente novamente.';
}

/**
 * Confirma com o backend se a sessão (cookie) ainda é válida. Qualquer falha significa anônimo.
 * Sem `staleTime` finito, a sessão só é consultada uma vez por carregamento da página; depois, o
 * estado é mantido por `entrar`, `sair` e pela camada HTTP.
 */
export const consultaAutenticacao = queryOptions({
  queryKey: chaveAutenticacao,
  queryFn: async (): Promise<Usuario | null> => {
    try {
      return await chamarApi<Usuario>('/backend/autenticacao');
    } catch {
      return null;
    }
  },
  staleTime: Infinity,
});

/**
 * Autentica sem alterar o estado da aplicação. Quem precisa decidir antes de aceitar o usuário
 * (como o modal de reautenticação) usa esta função; os demais, `entrar`.
 * Com `aba`, o login é feito para esse código de aba, e não para o atual.
 */
export function autenticar(usuario: string, senha: string, aba?: string): Promise<Usuario> {
  return chamarApi<Usuario>('/backend/autenticacao', {
    headers: {
      Authorization: cabecalhoBasic(usuario, senha),
      ...(aba ? { 'X-Aba': aba } : {}),
    },
  });
}

export async function entrar(usuario: string, senha: string): Promise<Usuario> {
  // Cada login usa um código de aba novo: a aba duplicada começa com o código da original, e
  // entrar com outra conta nela não pode trocar o usuário da original.
  const aba = gerarAba();
  const autenticado = await autenticar(usuario, senha, aba);
  fixarAba(aba);
  // Dados guardados de outra conta não podem aparecer para quem acabou de entrar.
  limparDadosDaConta();
  clienteConsultas.setQueryData(chaveAutenticacao, autenticado);
  return autenticado;
}

/**
 * Apaga os dados guardados da conta, menos a consulta da autenticação: quem já a observa (como o
 * cabeçalho com o botão Sair e o menu) precisa ver a troca de usuário, e `clear()` a desligaria.
 */
function limparDadosDaConta(): void {
  clienteConsultas.removeQueries({
    predicate: (consulta) => consulta.queryKey[0] !== chaveAutenticacao[0],
  });
}

/** Encerra o login desta aba no backend, sem mexer no estado da aplicação. Falhas são ignoradas. */
export async function encerrarSessao(): Promise<void> {
  await chamarApi('/backend/sair', { method: 'POST' }).catch(() => undefined);
}

export async function sair(): Promise<void> {
  await encerrarSessao();
  limparDadosDaConta();
  clienteConsultas.setQueryData(chaveAutenticacao, null);
}

export function usuarioAtual(): Usuario | null {
  return clienteConsultas.getQueryData<Usuario | null>(chaveAutenticacao) ?? null;
}

export function useAutenticacao() {
  const { data } = useQuery(consultaAutenticacao);
  const usuario = data ?? null;

  return {
    autenticado: usuario !== null,
    usuario: usuario?.usuario ?? null,
    autorizacoes: usuario?.autorizacoes ?? [],
    /** Autorizações do agregado (ex.: `autorizacoesDe<IAgregadoAutorizacoes>('agregado')`). */
    autorizacoesDe: <T extends IAgregadoAutorizacoes = IAgregadoAutorizacoes>(agregado: string) =>
      usuario?.[agregado] as T | undefined,
  };
}

/** Loader das rotas protegidas: sem sessão válida, vai para o login e volta depois. */
export async function exigirAutenticacao({ request }: LoaderFunctionArgs) {
  const usuario = await clienteConsultas.ensureQueryData(consultaAutenticacao);
  if (!usuario) {
    const { pathname, search } = new URL(request.url);
    throw redirect(`/login?retorno=${encodeURIComponent(pathname + search)}`);
  }
  return null;
}

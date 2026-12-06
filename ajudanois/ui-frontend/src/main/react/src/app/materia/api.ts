import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../d5';

/** F10 - Gerenciamento de matérias: chamadas ao backend. */

const BASE = '/backend/administrativo/materia';
export const CAMINHO_MATERIAS = '/administrativo/materia/pesquisa';

export interface MateriaResumo {
  identificador: string;
  codigo: string;
  nome: string;
  arquivada: boolean;
  quantidadeProfessores: number;
  quantidadeSalas: number;
  quantidadeProcessosSeletivos: number;
}

export interface Materia {
  identificador?: string | null;
  codigo: string;
  nome: string;
  descricao?: string | null;
  professores: string[];
  arquivada?: boolean;
}

export interface Pesquisa {
  termo?: string;
  /** `undefined` traz ativas e arquivadas. */
  arquivada?: boolean;
}

interface ResultadoPesquisa {
  resultado: { projecoes: MateriaResumo[]; total: number };
}

export const chaveMaterias = ['materia'] as const;

export function consultaMaterias(pesquisa: Pesquisa = {}) {
  const parametros = new URLSearchParams({ ordenacao: 'CODIGO', tamanhoPagina: '1000' });
  if (pesquisa.arquivada !== undefined) {
    parametros.set('arquivada', String(pesquisa.arquivada));
  }
  if (pesquisa.termo) {
    parametros.set('termo', pesquisa.termo);
  }
  return queryOptions({
    queryKey: [...chaveMaterias, 'pesquisa', pesquisa],
    queryFn: async () =>
      (await chamarApi<ResultadoPesquisa>(`${BASE}/pesquisa?${parametros}`)).resultado.projecoes,
  });
}

export function consultaInclusaoMateria() {
  return queryOptions({
    queryKey: [...chaveMaterias, 'inclusao'],
    queryFn: () => chamarApi(`${BASE}/inclusao`),
  });
}

export function consultaMateria(identificador: string, operacao: 'alteracao' | 'exclusao') {
  return queryOptions({
    queryKey: [...chaveMaterias, operacao, identificador],
    queryFn: async () =>
      (await chamarApi<{ agregado: Materia }>(`${BASE}/${identificador}/${operacao}`)).agregado,
  });
}

export const incluirMateria = (materia: Materia) =>
  chamarApi(`${BASE}/incluir`, { method: 'POST', corpo: materia });

export const alterarMateria = (identificador: string, materia: Materia) =>
  chamarApi(`${BASE}/${identificador}/alterar`, { method: 'POST', corpo: materia });

export const excluirMateria = (identificador: string) =>
  chamarApi(`${BASE}/${identificador}/excluir`, { method: 'POST' });

export const arquivarMateria = (identificador: string, arquivar: boolean) =>
  chamarApi(`${BASE}/${identificador}/${arquivar ? 'arquivar' : 'desarquivar'}`, { method: 'POST' });

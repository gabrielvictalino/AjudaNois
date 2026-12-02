import type { RouteObject } from 'react-router';
import { Materias } from './Materias';
import { AlteracaoMateria, ExclusaoMateria, InclusaoMateria } from './PaginasMateria';

/** Rotas da F10 - Gerenciamento de matérias: a lista e uma página para cada parte. */
export const rotasMateria: RouteObject[] = [
  { path: 'administrativo/materia/pesquisa', element: <Materias /> },
  { path: 'administrativo/materia/inclusao', element: <InclusaoMateria /> },
  { path: 'administrativo/materia/:id/alteracao', element: <AlteracaoMateria /> },
  { path: 'administrativo/materia/:id/exclusao', element: <ExclusaoMateria /> },
];

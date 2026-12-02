import type { RouteObject } from 'react-router';
import { AlteracaoTipo } from './AlteracaoTipo';
import { DetalhesTipo } from './DetalhesTipo';
import { ExclusaoTipo } from './ExclusaoTipo';
import { InclusaoTipo } from './InclusaoTipo';
import { TiposPostagem } from './TiposPostagem';

/** Rotas da F01 - Gerenciamento de postagens: a lista e uma página para cada parte. */
export const rotasTiposPostagem: RouteObject[] = [
  { path: 'sala/tipo-postagem/pesquisa', element: <TiposPostagem /> },
  { path: 'sala/tipo-postagem/inclusao', element: <InclusaoTipo /> },
  { path: 'sala/tipo-postagem/:id/visualizacao', element: <DetalhesTipo /> },
  { path: 'sala/tipo-postagem/:id/alteracao', element: <AlteracaoTipo /> },
  { path: 'sala/tipo-postagem/:id/exclusao', element: <ExclusaoTipo /> },
];

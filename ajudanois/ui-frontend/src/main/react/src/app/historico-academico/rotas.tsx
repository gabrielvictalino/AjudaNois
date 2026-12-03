import type { RouteObject } from 'react-router';
import { ConferenciaHistorico } from './ConferenciaHistorico';
import { EnvioHistorico } from './EnvioHistorico';
import { HistoricoAcademico } from './HistoricoAcademico';

/** Rotas do histórico acadêmico da F03: a página do menu, o envio do PDF e a conferência. */
export const rotasHistoricoAcademico: RouteObject[] = [
  { path: 'selecao/historico-academico/visualizacao', element: <HistoricoAcademico /> },
  { path: 'selecao/historico-academico/envio', element: <EnvioHistorico /> },
  { path: 'selecao/historico-academico/conferencia', element: <ConferenciaHistorico /> },
];

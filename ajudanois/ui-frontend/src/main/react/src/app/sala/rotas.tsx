import { Navigate, useSearchParams, type RouteObject } from 'react-router';
import { AlteracaoSala } from './AlteracaoSala';
import { caminhoParticipantes, CAMINHO_SALAS } from './api';
import { EntradaSala } from './EntradaSala';
import { ExclusaoSala } from './ExclusaoSala';
import { InclusaoSala } from './InclusaoSala';
import { ParticipantesSala } from './ParticipantesSala';
import { Salas } from './Salas';
import { SalasExcluidas } from './SalasExcluidas';
import { SalaVisualizacao } from './SalaVisualizacao';

/** A aba "Pessoas" leva a `participantes?sala=:id`; a página própria é `/:id/participantes`. */
function RedirecionarParticipantes() {
  const [parametros] = useSearchParams();
  const sala = parametros.get('sala');
  return <Navigate to={sala ? caminhoParticipantes(sala) : CAMINHO_SALAS} replace />;
}

/** Rotas da F04 - Gerenciamento de salas: a lista e uma página para cada parte. */
export const rotasSala: RouteObject[] = [
  { path: 'administrativo/sala/pesquisa', element: <Salas /> },
  { path: 'administrativo/sala/inclusao', element: <InclusaoSala /> },
  { path: 'administrativo/sala/entrada', element: <EntradaSala /> },
  { path: 'administrativo/sala/excluidas', element: <SalasExcluidas /> },
  { path: 'administrativo/sala/participantes', element: <RedirecionarParticipantes /> },
  { path: 'administrativo/sala/:id/visualizacao', element: <SalaVisualizacao /> },
  { path: 'administrativo/sala/:id/participantes', element: <ParticipantesSala /> },
  { path: 'administrativo/sala/:id/alteracao', element: <AlteracaoSala /> },
  { path: 'administrativo/sala/:id/exclusao', element: <ExclusaoSala /> },
];

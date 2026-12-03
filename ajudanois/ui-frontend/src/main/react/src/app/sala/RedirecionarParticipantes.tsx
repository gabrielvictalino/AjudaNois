import { Navigate, useSearchParams } from 'react-router';
import { caminhoParticipantes, CAMINHO_SALAS } from './api';

/** A aba "Pessoas" leva a `participantes?sala=:id`; a página própria é `/:id/participantes`. */
export function RedirecionarParticipantes() {
  const [parametros] = useSearchParams();
  const sala = parametros.get('sala');
  return <Navigate to={sala ? caminhoParticipantes(sala) : CAMINHO_SALAS} replace />;
}

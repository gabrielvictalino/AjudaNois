import { useSuspenseQuery } from '@tanstack/react-query';
import { useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { consultaSala } from '../sala/api';
import { CabecalhoSala } from '../sala/CabecalhoSala';
import { consultaAvaliacoes } from './api';
import { ConteudoAvaliacoes } from './ConteudoAvaliacoes';

export const loader = async ({ request }: LoaderFunctionArgs) => {
  const sala = new URL(request.url).searchParams.get('sala') || undefined;
  if (sala) {
    await clienteConsultas.ensureQueryData(consultaSala(sala));
  }
  return clienteConsultas.ensureQueryData(consultaAvaliacoes(sala));
};

/**
 * Página "Avaliações" (F13): na aba da sala, o professor dela e a coordenação leem as avaliações da
 * sala; pelo menu, a coordenação lê as de todas as salas. O autor nunca aparece (RN008 e RN009).
 */
export function Avaliacoes() {
  const [parametros] = useSearchParams();
  const sala = parametros.get('sala') || undefined;
  const { data } = useSuspenseQuery(consultaAvaliacoes(sala));

  if (sala) {
    return <CabecalhoSala id={sala}>{() => <ConteudoAvaliacoes dados={data} />}</CabecalhoSala>;
  }
  return (
    <div>
      <div className="mb-4">
        <h1 className="h3 mb-1">Avaliações</h1>
        <p className="text-secondary mb-0">
          As avaliações dos monitores feitas pelos alunos em todas as salas. Todas são anônimas: o
          nome de quem avaliou não aparece.
        </p>
      </div>
      <ConteudoAvaliacoes dados={data} comSala />
    </div>
  );
}

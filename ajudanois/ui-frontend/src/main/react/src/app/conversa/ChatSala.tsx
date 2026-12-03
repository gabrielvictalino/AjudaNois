import { useSuspenseQuery } from '@tanstack/react-query';
import { Navigate, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { CabecalhoSala } from '../sala/CabecalhoSala';
import { consultaSala } from '../sala/api';
import { consultaChatSala } from './api';
import { PainelConversa } from './PainelConversa';

export const loader = async ({ request }: LoaderFunctionArgs) => {
  const sala = new URL(request.url).searchParams.get('sala');
  if (!sala) return null;
  return Promise.all([
    clienteConsultas.ensureQueryData(consultaSala(sala)),
    clienteConsultas.ensureQueryData(consultaChatSala(sala)),
  ]);
};

function Chat({ sala }: { sala: string }) {
  const { data: conversa } = useSuspenseQuery(consultaChatSala(sala));
  return <PainelConversa conversa={conversa} />;
}

/** RN004: a aba "Chat da sala", com todos os participantes ativos da sala. */
export function ChatSala() {
  const [parametros] = useSearchParams();
  const sala = parametros.get('sala');
  if (!sala) return <Navigate to="/administrativo/sala/pesquisa" replace />;
  return (
    <CabecalhoSala id={sala}>
      {() => (
        <>
          <h2 className="h5 mb-3">Chat da sala</h2>
          <Chat sala={sala} />
        </>
      )}
    </CabecalhoSala>
  );
}

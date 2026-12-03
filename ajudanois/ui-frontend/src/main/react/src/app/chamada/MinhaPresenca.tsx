import { useSuspenseQuery } from '@tanstack/react-query';
import { Card } from 'react-bootstrap';
import { clienteConsultas } from '../../d5';
import { consultaPainel } from './api';
import { CartaoPresenca } from './CartaoPresenca';

export const loader = () => clienteConsultas.ensureQueryData(consultaPainel);

/** Painel "Minha presença" (RN009): o percentual e as chamadas de cada sala do aluno. */
export function MinhaPresenca() {
  const { data: salas } = useSuspenseQuery(consultaPainel);
  return (
    <div>
      <h1 className="h3 mb-1">Minha presença</h1>
      <p className="text-secondary mb-4">
        Percentual de presença em cada sala: presenças sobre as chamadas encerradas desde que você
        entrou na sala.
      </p>
      {salas.length === 0 ? (
        <Card body className="text-secondary shadow-sm">
          Nenhuma chamada para você ainda.
        </Card>
      ) : (
        salas.map((sala) => <CartaoPresenca key={sala.sala} presenca={sala} comNomeSala />)
      )}
    </div>
  );
}

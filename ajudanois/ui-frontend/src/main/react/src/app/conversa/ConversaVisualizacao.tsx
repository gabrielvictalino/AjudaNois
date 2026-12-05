import { useSuspenseQuery } from '@tanstack/react-query';
import { useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { caminhoChatSala, consultaConversa } from './api';
import { Avatar } from './Avatar';
import { PainelConversa } from './PainelConversa';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaConversa(params['id']!));

/** Uma conversa individual (ou o chat de uma sala, aberto pela lista de Mensagens). */
export function ConversaVisualizacao() {
  const { id = '' } = useParams();
  const { data: conversa } = useSuspenseQuery(consultaConversa(id));
  const titulo =
    conversa.tipo === 'INDIVIDUAL'
      ? (conversa.outraPessoa?.nome ?? 'Conversa')
      : `Chat da sala ${conversa.salaNome ?? ''}`;

  return (
    <div>
      <Voltar />
      <div className="d-flex align-items-center gap-3 mb-4">
        <Avatar
          nome={conversa.tipo === 'INDIVIDUAL' ? titulo : (conversa.salaNome ?? '#')}
          tamanho={48}
        />
        <div>
          <h1 className="h3 mb-0">{titulo}</h1>
          <span className="text-secondary">
            {conversa.tipo === 'INDIVIDUAL'
              ? conversa.outraPessoa?.email
              : conversa.sala && (
                  <a href={caminhoChatSala(conversa.sala)}>Abrir na página da sala</a>
                )}
          </span>
        </div>
      </div>
      <PainelConversa key={conversa.identificador} conversa={conversa} />
    </div>
  );
}

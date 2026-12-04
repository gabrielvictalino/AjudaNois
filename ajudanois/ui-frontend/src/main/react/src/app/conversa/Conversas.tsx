import { useSuspenseQuery } from '@tanstack/react-query';
import { Card } from 'react-bootstrap';
import { Link } from 'react-router';
import { clienteConsultas } from '../../d5';
import { CAMINHO_NOVA_CONVERSA, consultaConversas } from './api';
import { ListaConversas } from './ListaConversas';

export const loader = () => clienteConsultas.ensureQueryData(consultaConversas());

/**
 * Página da F07 - Canal de comunicação: as conversas de quem está logado, com as não lidas. A
 * conversa nova começa pelo avatar da pessoa, na página "Nova conversa".
 */
export function Conversas() {
  const { data: conversas } = useSuspenseQuery(consultaConversas());

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Mensagens</h1>
          <p className="text-secondary mb-0">
            Suas conversas individuais e os chats das salas de que você participa. O chat de cada
            sala também fica na aba "Chat da sala".
          </p>
        </div>
        <Link to={CAMINHO_NOVA_CONVERSA} className="btn btn-primary">
          Nova conversa
        </Link>
      </div>

      <Card className="shadow-sm">
        {conversas.length === 0 ? (
          <Card.Body className="text-secondary">
            Nenhuma conversa por aqui. Use "Nova conversa" para falar com alguém das suas salas.
          </Card.Body>
        ) : (
          <ListaConversas conversas={conversas} />
        )}
      </Card>
    </div>
  );
}

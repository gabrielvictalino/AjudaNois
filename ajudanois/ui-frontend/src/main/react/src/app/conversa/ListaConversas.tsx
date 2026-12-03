import { Badge, ListGroup } from 'react-bootstrap';
import { Link } from 'react-router';
import { caminhoConversa, formatarMomento, type ConversaResumo } from './api';
import { Avatar } from './Avatar';

function titulo(conversa: ConversaResumo): string {
  if (conversa.tipo === 'INDIVIDUAL') return conversa.outraPessoa?.nome ?? 'Conversa';
  return `Chat da sala ${conversa.salaNome ?? ''}`.trim();
}

/** As conversas, cada uma com as mensagens não lidas (RN010) e a última mensagem. */
export function ListaConversas({ conversas }: { conversas: ConversaResumo[] }) {
  return (
    <ListGroup variant="flush">
      {conversas.map((conversa) => (
        <ListGroup.Item
          key={conversa.identificador}
          action
          as={Link}
          to={caminhoConversa(conversa.identificador)}
          className="d-flex align-items-center gap-3 py-3"
        >
          <Avatar
            nome={conversa.tipo === 'INDIVIDUAL' ? titulo(conversa) : (conversa.salaNome ?? '#')}
          />
          <div className="flex-grow-1 min-w-0">
            <div className={conversa.naoLidas > 0 ? 'fw-semibold' : undefined}>
              {titulo(conversa)}
            </div>
            <small className="text-secondary">
              {conversa.tipo === 'INDIVIDUAL' ? 'Conversa individual' : 'Chat geral da sala'}
              {' · '}
              {conversa.ultimaMensagemEm
                ? `última mensagem em ${formatarMomento(conversa.ultimaMensagemEm)}`
                : 'nenhuma mensagem ainda'}
            </small>
          </div>
          {conversa.naoLidas > 0 && (
            <Badge bg="primary" pill title="Mensagens não lidas">
              {conversa.naoLidas} {conversa.naoLidas === 1 ? 'nova' : 'novas'}
            </Badge>
          )}
        </ListGroup.Item>
      ))}
    </ListGroup>
  );
}

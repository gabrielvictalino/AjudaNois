import { Badge, Card, ListGroup } from 'react-bootstrap';
import { type Pessoa } from './api';

export function ListaPessoas({
  titulo,
  pessoas,
  vazio,
  acao,
}: {
  titulo: string;
  pessoas: Pessoa[];
  vazio: string;
  acao?: (pessoa: Pessoa) => React.ReactNode;
}) {
  return (
    <Card className="shadow-sm mb-4">
      <Card.Header className="bg-white fw-semibold">
        {titulo}{' '}
        <Badge bg="light" text="dark">
          {pessoas.length}
        </Badge>
      </Card.Header>
      {pessoas.length === 0 ? (
        <Card.Body className="text-secondary">{vazio}</Card.Body>
      ) : (
        <ListGroup variant="flush">
          {pessoas.map((pessoa) => (
            <ListGroup.Item
              key={pessoa.email}
              className="d-flex justify-content-between align-items-center gap-2"
            >
              <div>
                <div>{pessoa.nome}</div>
                <small className="text-secondary">{pessoa.email}</small>
              </div>
              {acao?.(pessoa)}
            </ListGroup.Item>
          ))}
        </ListGroup>
      )}
    </Card>
  );
}

/** Convite por e-mail de vários alunos de uma vez (RN008); cada aluno recebe o convite por e-mail. */

import { Badge } from 'react-bootstrap';
import { NOMES_PAPEIS, type Papel } from '../navegacao';

export function BadgePapel({ papel }: { papel: Papel }) {
  return (
    <Badge bg="light" text="dark" className="border">
      {NOMES_PAPEIS[papel]}
    </Badge>
  );
}

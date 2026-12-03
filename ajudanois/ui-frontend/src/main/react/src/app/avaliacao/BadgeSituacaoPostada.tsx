import { Badge } from 'react-bootstrap';
import type { SituacaoPostada } from './api';

export function BadgeSituacaoPostada({ situacao }: { situacao: SituacaoPostada }) {
  return situacao === 'ABERTA' ? (
    <Badge bg="success">Aberta</Badge>
  ) : (
    <Badge bg="secondary">Encerrada</Badge>
  );
}

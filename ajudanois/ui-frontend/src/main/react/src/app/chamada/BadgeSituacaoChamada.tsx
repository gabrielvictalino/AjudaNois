import { Badge } from 'react-bootstrap';
import type { SituacaoChamada } from './api';

const ROTULOS: Record<SituacaoChamada, { texto: string; cor: string }> = {
  ABERTA: { texto: 'Aberta', cor: 'success' },
  ENCERRADA: { texto: 'Encerrada', cor: 'secondary' },
  CANCELADA: { texto: 'Cancelada', cor: 'danger' },
};

export function BadgeSituacaoChamada({ situacao }: { situacao: SituacaoChamada }) {
  const { texto, cor } = ROTULOS[situacao];
  return <Badge bg={cor}>{texto}</Badge>;
}

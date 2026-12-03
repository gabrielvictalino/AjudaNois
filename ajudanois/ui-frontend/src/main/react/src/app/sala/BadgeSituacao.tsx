import { Badge } from 'react-bootstrap';
import type { SituacaoSala } from './api';

const ROTULOS: Record<SituacaoSala, { texto: string; cor: string }> = {
  ATIVA: { texto: 'Ativa', cor: 'success' },
  ARQUIVADA: { texto: 'Arquivada', cor: 'secondary' },
  EXCLUIDA: { texto: 'Excluída', cor: 'danger' },
};

export function BadgeSituacao({ situacao }: { situacao: SituacaoSala }) {
  const { texto, cor } = ROTULOS[situacao];
  return <Badge bg={cor}>{texto}</Badge>;
}

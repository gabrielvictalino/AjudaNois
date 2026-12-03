import { Badge } from 'react-bootstrap';
import type { SituacaoAvaliacao } from './api';

const ROTULOS: Record<SituacaoAvaliacao, { texto: string; cor: string }> = {
  ENVIADA: { texto: 'Enviada', cor: 'success' },
  EDITADA: { texto: 'Editada', cor: 'info' },
  EXCLUIDA: { texto: 'Excluída', cor: 'secondary' },
};

export function BadgeSituacaoAvaliacao({ situacao }: { situacao: SituacaoAvaliacao }) {
  const { texto, cor } = ROTULOS[situacao];
  return (
    <Badge bg={cor} text={cor === 'info' ? 'dark' : undefined}>
      {texto}
    </Badge>
  );
}

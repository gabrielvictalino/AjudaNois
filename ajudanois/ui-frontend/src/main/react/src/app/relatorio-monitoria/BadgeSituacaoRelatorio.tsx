import { Badge } from 'react-bootstrap';
import type { SituacaoRelatorio } from './api';

const ROTULOS: Record<SituacaoRelatorio, { texto: string; cor: string }> = {
  RASCUNHO: { texto: 'Rascunho', cor: 'warning' },
  ENVIADO: { texto: 'Enviado', cor: 'success' },
  EXCLUIDO: { texto: 'Excluído', cor: 'secondary' },
};

export function BadgeSituacaoRelatorio({ situacao }: { situacao: SituacaoRelatorio }) {
  const { texto, cor } = ROTULOS[situacao];
  return (
    <Badge bg={cor} text={situacao === 'RASCUNHO' ? 'dark' : undefined}>
      {texto}
    </Badge>
  );
}

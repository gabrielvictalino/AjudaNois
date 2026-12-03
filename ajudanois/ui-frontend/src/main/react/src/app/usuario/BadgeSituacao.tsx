import { Badge } from 'react-bootstrap';
import { NOMES_SITUACOES, type Situacao } from './api';

const CORES_SITUACOES: Record<Situacao, string> = {
  CONVITE_PENDENTE: 'warning',
  ATIVO: 'success',
  REMOVIDO: 'secondary',
};

export function BadgeSituacao({ situacao }: { situacao: Situacao }) {
  return (
    <Badge
      bg={CORES_SITUACOES[situacao]}
      text={situacao === 'CONVITE_PENDENTE' ? 'dark' : undefined}
    >
      {NOMES_SITUACOES[situacao]}
    </Badge>
  );
}

import { Badge } from 'react-bootstrap';
import type { SituacaoEntrega } from './api';

const ROTULOS: Record<SituacaoEntrega, { texto: string; cor: string }> = {
  PENDENTE: { texto: 'Pendente', cor: 'warning' },
  AGUARDANDO_CORRECAO: { texto: 'Aguardando correção', cor: 'info' },
  CORRIGIDA: { texto: 'Corrigida', cor: 'success' },
  NAO_ENTREGUE: { texto: 'Não entregue', cor: 'danger' },
};

/** Situação da entrega do aluno (RN014). */
export function BadgeSituacaoEntrega({
  situacao,
  atrasada = false,
}: {
  situacao: SituacaoEntrega;
  atrasada?: boolean;
}) {
  const { texto, cor } = ROTULOS[situacao];
  return (
    <span className="d-inline-flex gap-1">
      <Badge bg={cor} text={cor === 'warning' || cor === 'info' ? 'dark' : undefined}>
        {texto}
      </Badge>
      {atrasada && <Badge bg="secondary">Entregue com atraso</Badge>}
    </span>
  );
}

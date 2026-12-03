import { Badge } from 'react-bootstrap';
import type { SituacaoInscricao } from './api';

const SITUACOES_INSCRICAO: Record<SituacaoInscricao, { texto: string; cor: string }> = {
  INSCRITA: { texto: 'Aguardando avaliação', cor: 'warning' },
  APROVADA: { texto: 'Aprovado', cor: 'success' },
  REPROVADA: { texto: 'Lista de espera', cor: 'secondary' },
  CANCELADA: { texto: 'Cancelada', cor: 'light' },
};

export function BadgeInscricao({ situacao }: { situacao: SituacaoInscricao }) {
  const { texto, cor } = SITUACOES_INSCRICAO[situacao];
  return (
    <Badge bg={cor} text={cor === 'light' || cor === 'warning' ? 'dark' : undefined}>
      {texto}
    </Badge>
  );
}

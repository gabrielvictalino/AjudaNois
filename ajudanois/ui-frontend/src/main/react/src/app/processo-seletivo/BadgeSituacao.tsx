import { Badge } from 'react-bootstrap';
import type { SituacaoInscricao, SituacaoProcesso } from './api';

export const SITUACOES_PROCESSO: Record<SituacaoProcesso, { texto: string; cor: string }> = {
  AGENDADO: { texto: 'Agendado', cor: 'info' },
  INSCRICOES_ABERTAS: { texto: 'Inscrições abertas', cor: 'success' },
  EM_AVALIACAO: { texto: 'Em avaliação', cor: 'warning' },
  FINALIZADO: { texto: 'Finalizado', cor: 'primary' },
  CANCELADO: { texto: 'Cancelado', cor: 'secondary' },
};

const SITUACOES_INSCRICAO: Record<SituacaoInscricao, { texto: string; cor: string }> = {
  INSCRITA: { texto: 'Aguardando avaliação', cor: 'warning' },
  APROVADA: { texto: 'Aprovado', cor: 'success' },
  REPROVADA: { texto: 'Lista de espera', cor: 'secondary' },
  CANCELADA: { texto: 'Cancelada', cor: 'light' },
};

export function BadgeSituacao({ situacao }: { situacao: SituacaoProcesso }) {
  const { texto, cor } = SITUACOES_PROCESSO[situacao];
  return <Badge bg={cor}>{texto}</Badge>;
}

export function BadgeInscricao({ situacao }: { situacao: SituacaoInscricao }) {
  const { texto, cor } = SITUACOES_INSCRICAO[situacao];
  return (
    <Badge bg={cor} text={cor === 'light' || cor === 'warning' ? 'dark' : undefined}>
      {texto}
    </Badge>
  );
}

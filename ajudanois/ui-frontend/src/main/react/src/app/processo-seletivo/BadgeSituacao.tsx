import { Badge } from 'react-bootstrap';
import type { SituacaoProcesso } from './api';

export const SITUACOES_PROCESSO: Record<SituacaoProcesso, { texto: string; cor: string }> = {
  AGENDADO: { texto: 'Agendado', cor: 'info' },
  INSCRICOES_ABERTAS: { texto: 'Inscrições abertas', cor: 'success' },
  EM_AVALIACAO: { texto: 'Em avaliação', cor: 'warning' },
  FINALIZADO: { texto: 'Finalizado', cor: 'primary' },
  CANCELADO: { texto: 'Cancelado', cor: 'secondary' },
};

export function BadgeSituacao({ situacao }: { situacao: SituacaoProcesso }) {
  const { texto, cor } = SITUACOES_PROCESSO[situacao];
  return <Badge bg={cor}>{texto}</Badge>;
}

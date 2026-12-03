import { Badge } from 'react-bootstrap';
import type { SituacaoCertificado } from './api';

const ROTULOS: Record<SituacaoCertificado, { texto: string; cor: string }> = {
  AGUARDANDO_AVAL: { texto: 'Aguardando aval', cor: 'warning' },
  DISPONIVEL: { texto: 'Disponível', cor: 'success' },
  RECUSADO: { texto: 'Recusado', cor: 'danger' },
  CANCELADO: { texto: 'Cancelado', cor: 'secondary' },
};

interface Props {
  situacao: SituacaoCertificado;
  /** RN013: para o monitor, o certificado aguardando aval aparece como "Em análise". */
  doMonitor?: boolean;
}

export function BadgeSituacaoCertificado({ situacao, doMonitor = false }: Props) {
  const { texto, cor } = ROTULOS[situacao];
  const emAnalise = doMonitor && situacao === 'AGUARDANDO_AVAL';
  return (
    <Badge bg={cor} text={situacao === 'AGUARDANDO_AVAL' ? 'dark' : undefined}>
      {emAnalise ? 'Em análise' : texto}
    </Badge>
  );
}

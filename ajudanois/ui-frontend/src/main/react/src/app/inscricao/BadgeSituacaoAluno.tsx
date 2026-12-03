import { Badge } from 'react-bootstrap';
import type { SituacaoParaAluno } from './api';

const SITUACOES: Record<SituacaoParaAluno, { texto: string; cor: string }> = {
  INSCRITO: { texto: 'Inscrito', cor: 'primary' },
  AGUARDANDO_RESULTADO: { texto: 'Aguardando resultado', cor: 'warning' },
  APROVADO: { texto: 'Aprovado', cor: 'success' },
  REPROVADO: { texto: 'Reprovado', cor: 'secondary' },
  CANCELADO: { texto: 'Cancelado', cor: 'light' },
};

/** Situação da inscrição como o aluno a vê (F03, RN013). */
export function BadgeSituacaoAluno({ situacao }: { situacao: SituacaoParaAluno }) {
  const { texto, cor } = SITUACOES[situacao];
  return (
    <Badge bg={cor} text={cor === 'light' || cor === 'warning' ? 'dark' : undefined}>
      {texto}
    </Badge>
  );
}

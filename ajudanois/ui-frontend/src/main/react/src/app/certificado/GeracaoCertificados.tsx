import { Button, Card } from 'react-bootstrap';
import { Link } from 'react-router';
import { Voltar } from './Voltar';
import { CAMINHO_PESQUISA, gerarCertificados } from './api';
import { useAcaoCertificado } from './useAcaoCertificado';

/**
 * F08, RN006 antecipada: o sistema gera os certificados sozinho no último dia do semestre. Para a
 * apresentação, a coordenação pode gerar agora os do semestre atual.
 */
export function GeracaoCertificados() {
  const gerar = useAcaoCertificado(
    () => gerarCertificados(),
    'Geração concluída.',
    CAMINHO_PESQUISA,
  );

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Gerar certificados agora</h1>
      <p className="text-secondary">
        O sistema gera os certificados sozinho no último dia do semestre (31 de julho e 31 de
        dezembro). Aqui a coordenação adianta essa geração para o semestre atual: cada monitor
        aprovado num processo seletivo do semestre ganha um certificado aguardando aval. Quem já tem
        o certificado da matéria no semestre não ganha outro.
      </p>
      <Card className="shadow-sm">
        <Card.Body className="d-flex gap-2">
          <Button onClick={() => gerar.mutate(undefined)} disabled={gerar.isPending}>
            {gerar.isPending ? 'Gerando...' : 'Gerar certificados do semestre atual'}
          </Button>
          <Link to={CAMINHO_PESQUISA} className="btn btn-outline-secondary">
            Cancelar
          </Link>
        </Card.Body>
      </Card>
    </div>
  );
}

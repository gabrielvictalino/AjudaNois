import { Button, Card } from 'react-bootstrap';
import { Link, useParams } from 'react-router';
import { Voltar } from './Voltar';
import { CAMINHO_CONFIGURACOES, excluirAssinatura } from './api';
import { useSalvarConfiguracao } from './useSalvarConfiguracao';

/** RN002: sem assinatura, nenhum certificado é aprovado nem reemitido. */
export function ExclusaoAssinatura() {
  const { id = '' } = useParams();
  const excluir = useSalvarConfiguracao(() => excluirAssinatura(id), 'Assinatura excluída.');
  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">Excluir assinatura</h1>
      <Card className="shadow-sm">
        <Card.Body>
          <p>Tem certeza que quer excluir a assinatura dos certificados?</p>
          <p className="text-secondary">
            Os certificados já emitidos não mudam, mas nenhum certificado poderá ser aprovado nem
            reemitido até que outra assinatura seja cadastrada.
          </p>
          <div className="d-flex gap-2">
            <Button
              variant="danger"
              disabled={excluir.isPending}
              onClick={() => excluir.mutate(undefined)}
            >
              Excluir assinatura
            </Button>
            <Link to={CAMINHO_CONFIGURACOES} className="btn btn-outline-secondary">
              Cancelar
            </Link>
          </div>
        </Card.Body>
      </Card>
    </div>
  );
}

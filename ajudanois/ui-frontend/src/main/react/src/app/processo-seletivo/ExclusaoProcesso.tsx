import { useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card } from 'react-bootstrap';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { CAMINHO_PROCESSOS, caminhoProcesso, consultaProcesso, excluirProcesso } from './api';
import { useAcao } from './useAcao';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaProcesso(params['id']!));

export function ExclusaoProcesso() {
  const { id = '' } = useParams();
  const { data: processo } = useSuspenseQuery(consultaProcesso(id));
  const excluir = useAcao(
    () => excluirProcesso(id),
    'Processo seletivo excluído.',
    () => CAMINHO_PROCESSOS,
  );
  return (
    <div>
      <Voltar para={caminhoProcesso(id)} rotulo={processo.titulo} />
      <h1 className="h3 mb-4">Excluir processo seletivo</h1>
      <Card className="shadow-sm">
        <Card.Body>
          <p>
            Tem certeza que quer excluir o processo <strong>{processo.titulo}</strong>? Isso não
            pode ser desfeito. Um processo que já recebeu inscrições não pode ser excluído, só
            cancelado.
          </p>
          <div className="d-flex gap-2">
            <Button
              variant="danger"
              disabled={excluir.isPending}
              onClick={() => excluir.mutate(undefined)}
            >
              Excluir processo
            </Button>
            <Link to={caminhoProcesso(id)} className="btn btn-outline-secondary">
              Cancelar
            </Link>
          </div>
        </Card.Body>
      </Card>
    </div>
  );
}

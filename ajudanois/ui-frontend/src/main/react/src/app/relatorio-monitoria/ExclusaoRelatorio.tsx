import { useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card } from 'react-bootstrap';
import { Link, useParams, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { Voltar } from './Voltar';
import { caminhoPesquisa, caminhoRelatorio, consultaExclusao, excluirRelatorio } from './api';
import { useSalvarRelatorio } from './useSalvarRelatorio';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaExclusao(params['id']!));

/** Exclusão pelo autor: o rascunho some; o enviado fica só como excluído (RN006 e RN008). */
export function ExclusaoRelatorio() {
  const { id = '' } = useParams();
  const [parametros] = useSearchParams();
  const salaDaAba = parametros.get('sala');
  const { data: relatorio } = useSuspenseQuery(consultaExclusao(id));
  const rascunho = relatorio.situacao === 'RASCUNHO';
  const excluir = useSalvarRelatorio(
    () => excluirRelatorio(id),
    rascunho ? 'Rascunho excluído.' : 'Relatório excluído.',
    caminhoPesquisa(salaDaAba),
  );

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">Excluir relatório</h1>
      <Card className="shadow-sm">
        <Card.Body>
          <p>
            Tem certeza que quer excluir o relatório <strong>{relatorio.titulo}</strong>? Isso não
            pode ser desfeito.
          </p>
          <p className="text-secondary">
            {rascunho
              ? 'O rascunho será apagado sem deixar registro.'
              : 'O relatório continua na lista do professor e da coordenação apenas como "Relatório excluído pelo monitor", sem o título, a sala, o período e o texto.'}
          </p>
          <div className="d-flex gap-2">
            <Button variant="danger" disabled={excluir.isPending} onClick={() => excluir.mutate(undefined)}>
              Excluir relatório
            </Button>
            <Link to={caminhoRelatorio(id, 'visualizacao', salaDaAba)} className="btn btn-outline-secondary">
              Cancelar
            </Link>
          </div>
        </Card.Body>
      </Card>
    </div>
  );
}

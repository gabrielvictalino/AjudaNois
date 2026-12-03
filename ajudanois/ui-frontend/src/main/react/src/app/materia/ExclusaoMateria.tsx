import { useSuspenseQuery } from '@tanstack/react-query';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { CAMINHO_MATERIAS, excluirMateria, consultaMateria } from './api';
import { Voltar } from './Voltar';
import { useSalvar } from './useSalvar';
import { Button, Card } from 'react-bootstrap';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaMateria(params['id']!, 'exclusao'));

export function ExclusaoMateria() {
  const { id = '' } = useParams();
  const { data: materia } = useSuspenseQuery(consultaMateria(id, 'exclusao'));
  const excluir = useSalvar(() => excluirMateria(id), 'Matéria excluída.');
  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">Excluir matéria</h1>
      <Card className="shadow-sm">
        <Card.Body>
          <p>
            Tem certeza que quer excluir a matéria <strong>{materia.codigo} - {materia.nome}</strong>?
            Isso não pode ser desfeito. Se a matéria já foi usada por salas ou processos seletivos, ela só
            pode ser arquivada.
          </p>
          <div className="d-flex gap-2">
            <Button variant="danger" disabled={excluir.isPending} onClick={() => excluir.mutate(materia)}>
              Excluir matéria
            </Button>
            <Link to={CAMINHO_MATERIAS} className="btn btn-outline-secondary">
              Cancelar
            </Link>
          </div>
        </Card.Body>
      </Card>
    </div>
  );
}

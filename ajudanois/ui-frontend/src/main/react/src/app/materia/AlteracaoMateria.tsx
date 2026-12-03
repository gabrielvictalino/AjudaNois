import { useSuspenseQuery } from '@tanstack/react-query';
import { useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { alterarMateria, consultaMateria } from './api';
import { Voltar } from './Voltar';
import { useSalvar } from './useSalvar';
import { FormularioMateria } from './FormularioMateria';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaMateria(params['id']!, 'alteracao'));

export function AlteracaoMateria() {
  const { id = '' } = useParams();
  const { data: materia } = useSuspenseQuery(consultaMateria(id, 'alteracao'));
  const salvar = useSalvar((materia) => alterarMateria(id, materia), 'Matéria alterada.');
  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">Editar matéria</h1>
      <FormularioMateria inicial={materia} salvando={salvar.isPending} aoSalvar={salvar.mutate} />
    </div>
  );
}

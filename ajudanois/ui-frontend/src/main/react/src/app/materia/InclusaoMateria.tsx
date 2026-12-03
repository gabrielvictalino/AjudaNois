import { useSuspenseQuery } from '@tanstack/react-query';
import { clienteConsultas } from '../../d5';
import { incluirMateria, consultaInclusaoMateria } from './api';
import { Voltar } from './Voltar';
import { useSalvar } from './useSalvar';
import { FormularioMateria } from './FormularioMateria';

export const loader = () =>
  clienteConsultas.ensureQueryData(consultaInclusaoMateria());

export function InclusaoMateria() {
  useSuspenseQuery(consultaInclusaoMateria());
  const salvar = useSalvar(incluirMateria, 'Matéria cadastrada.');
  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">Nova matéria</h1>
      <FormularioMateria salvando={salvar.isPending} aoSalvar={salvar.mutate} />
    </div>
  );
}

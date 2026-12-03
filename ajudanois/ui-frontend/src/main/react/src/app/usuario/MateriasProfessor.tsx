import { useSuspenseQuery } from '@tanstack/react-query';
import { useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { caminhoUsuario, consultaUsuario } from './api';
import { CabecalhoPagina } from './CabecalhoPagina';
import { FormularioMaterias } from './FormularioMaterias';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaUsuario(params['id']!));

/** F09, RN011: o coordenador adiciona ou retira matérias que o professor leciona. */
export function MateriasProfessor() {
  const email = useParams()['id'] ?? '';
  const { data } = useSuspenseQuery(consultaUsuario(email));
  const nome = data.agregado.nome ?? email;

  return (
    <div style={{ maxWidth: '40rem' }}>
      <CabecalhoPagina
        titulo="Matérias que leciona"
        descricao={nome}
        trilha={[
          { rotulo: nome, caminho: caminhoUsuario(email, 'visualizacao') },
          { rotulo: 'Matérias' },
        ]}
      />
      <FormularioMaterias usuario={data.agregado} />
    </div>
  );
}

import { useSuspenseQuery } from '@tanstack/react-query';
import { useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import {
  caminhoProcesso,
  consultaOpcoes,
  consultaProcesso,
  editarProcesso,
  type DadosProcesso,
} from './api';
import { FormularioProcesso } from './FormularioProcesso';
import { useAcao } from './useAcao';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  Promise.all([
    clienteConsultas.ensureQueryData(consultaOpcoes),
    clienteConsultas.ensureQueryData(consultaProcesso(params['id']!)),
  ]);

export function AlteracaoProcesso() {
  const { id = '' } = useParams();
  const { data: materias } = useSuspenseQuery(consultaOpcoes);
  const { data: processo } = useSuspenseQuery(consultaProcesso(id));
  const salvar = useAcao(
    (dados: DadosProcesso) => editarProcesso(id, dados),
    'Processo seletivo alterado.',
    () => caminhoProcesso(id),
  );
  return (
    <div>
      <Voltar para={caminhoProcesso(id)} rotulo={processo.titulo} />
      <h1 className="h3 mb-4">Editar processo seletivo</h1>
      <FormularioProcesso
        materias={materias}
        inicial={processo}
        salvando={salvar.isPending}
        aoSalvar={salvar.mutate}
      />
    </div>
  );
}

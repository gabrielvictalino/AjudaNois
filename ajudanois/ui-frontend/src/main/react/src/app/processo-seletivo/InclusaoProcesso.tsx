import { useSuspenseQuery } from '@tanstack/react-query';
import { clienteConsultas } from '../../d5';
import { caminhoFormulario, consultaOpcoes, criarProcesso } from './api';
import { FormularioProcesso } from './FormularioProcesso';
import { useAcao } from './useAcao';
import { Voltar } from './Voltar';

export const loader = () => clienteConsultas.ensureQueryData(consultaOpcoes);

export function InclusaoProcesso() {
  const { data: materias } = useSuspenseQuery(consultaOpcoes);
  const salvar = useAcao(
    criarProcesso,
    'Processo seletivo criado. Agora monte o formulário de inscrição.',
    (criado) => caminhoFormulario(criado.identificador),
  );
  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">Novo processo seletivo</h1>
      <FormularioProcesso
        materias={materias}
        salvando={salvar.isPending}
        aoSalvar={salvar.mutate}
      />
    </div>
  );
}

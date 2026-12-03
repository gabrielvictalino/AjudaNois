import { useSuspenseQuery } from '@tanstack/react-query';
import { useParams, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { FormularioRelatorio, type RelatorioPreenchido } from './FormularioRelatorio';
import { Voltar } from './Voltar';
import { alterarRelatorio, caminhoRelatorio, consultaAlteracao, consultaRelatorio } from './api';
import { useSalvarRelatorio } from './useSalvarRelatorio';

export const loader = ({ params }: LoaderFunctionArgs) =>
  Promise.all([
    clienteConsultas.ensureQueryData(consultaAlteracao(params['id']!)),
    clienteConsultas.ensureQueryData(consultaRelatorio(params['id']!)),
  ]);

/** Edição do rascunho; a sala não muda (RN001 e RN006). */
export function AlteracaoRelatorio() {
  const { id = '' } = useParams();
  const [parametros] = useSearchParams();
  const salaDaAba = parametros.get('sala');
  const { data: relatorio } = useSuspenseQuery(consultaAlteracao(id));
  const { data: detalhes } = useSuspenseQuery(consultaRelatorio(id));
  const destino = caminhoRelatorio(id, 'visualizacao', salaDaAba);
  const salvar = useSalvarRelatorio(
    (campos: RelatorioPreenchido) =>
      alterarRelatorio(id, {
        identificador: id,
        sala: relatorio.sala,
        monitor: relatorio.monitor,
        titulo: campos.titulo.trim(),
        periodo: { inicio: campos.inicio, fim: campos.fim },
        texto: campos.texto.trim(),
        anexos: campos.anexos,
      }),
    'Rascunho salvo.',
    destino,
  );

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">Editar rascunho</h1>
      <FormularioRelatorio
        inicial={{
          sala: relatorio.sala,
          titulo: relatorio.titulo,
          inicio: relatorio.periodo.inicio,
          fim: relatorio.periodo.fim,
          texto: relatorio.texto,
        }}
        nomeSala={detalhes.salaNome ?? ''}
        anexosAtuais={relatorio.anexos}
        salvando={salvar.isPending}
        cancelar={destino}
        aoSalvar={salvar.mutate}
      />
    </div>
  );
}

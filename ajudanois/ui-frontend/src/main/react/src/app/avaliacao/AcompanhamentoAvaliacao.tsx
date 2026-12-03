import { useSuspenseQuery } from '@tanstack/react-query';
import { Card } from 'react-bootstrap';
import { useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { caminhoAvaliacoes, consultaAcompanhamento } from './api';
import { CartaoAvaliacao } from './CartaoAvaliacao';
import { CartaoPostada } from './CartaoPostada';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaAcompanhamento(params['id']!));

/**
 * Acompanhamento da avaliação postada (RN007): quantos responderam, a média de cada monitor e as
 * respostas, todas como “Aluno anônimo” (RN008).
 */
export function AcompanhamentoAvaliacao() {
  const { id = '' } = useParams();
  const { data } = useSuspenseQuery(consultaAcompanhamento(id));
  const { resumo } = data;
  return (
    <div>
      <Voltar para={caminhoAvaliacoes(resumo.sala)} rotulo="Avaliações da sala" />
      <h1 className="h3 mb-1">Acompanhamento da avaliação</h1>
      <p className="text-secondary mb-4">{resumo.salaNome}</p>
      <CartaoPostada postada={resumo} comLink={false} />
      {data.instrucoes && (
        <Card body className="shadow-sm mb-4">
          <strong>Instruções:</strong> {data.instrucoes}
        </Card>
      )}
      <h2 className="h5 mb-3">Respostas ({data.respostas.length})</h2>
      {data.respostas.length === 0 ? (
        <Card body className="text-secondary shadow-sm">
          Nenhum aluno respondeu ainda.
        </Card>
      ) : (
        data.respostas.map((resposta) => (
          <CartaoAvaliacao key={`${resposta.enviadaEm}-${resposta.monitor.email}`} avaliacao={resposta} />
        ))
      )}
    </div>
  );
}

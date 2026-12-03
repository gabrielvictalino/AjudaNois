import { useSuspenseQuery } from '@tanstack/react-query';
import { Badge, Card, Table } from 'react-bootstrap';
import { useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { consultaFrequencia } from './api';
import { Voltar } from './Voltar';

export const loader = ({ request }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(
    consultaFrequencia(new URL(request.url).searchParams.get('sala') ?? ''),
  );

/** Resumo com o percentual de presença de cada aluno da sala (RN011). */
export function ResumoPresenca() {
  const [parametros] = useSearchParams();
  const sala = parametros.get('sala') ?? '';
  const { data: resumo } = useSuspenseQuery(consultaFrequencia(sala));

  return (
    <div>
      <Voltar sala={sala} />
      <h1 className="h3 mb-1">Resumo de presença</h1>
      <p className="text-secondary">
        {resumo.nomeSala} ·{' '}
        {resumo.chamadasEncerradas === 1 ? '1 chamada encerrada' : `${resumo.chamadasEncerradas} chamadas encerradas`}.
        Para cada aluno contam só as chamadas a partir da entrada dele na sala.
      </p>
      <Card className="shadow-sm">
        {resumo.alunos.length === 0 ? (
          <Card.Body className="text-secondary">A sala ainda não tem alunos.</Card.Body>
        ) : (
          <Table responsive className="mb-0 align-middle">
            <thead className="table-light">
              <tr>
                <th>Aluno</th>
                <th>Presenças</th>
                <th>Percentual</th>
              </tr>
            </thead>
            <tbody>
              {resumo.alunos.map((linha) => (
                <tr key={linha.aluno.email}>
                  <td>
                    {linha.aluno.nome}
                    {!linha.naSala && (
                      <Badge bg="light" text="dark" className="ms-2">
                        saiu da sala
                      </Badge>
                    )}
                  </td>
                  <td>
                    {linha.presencas} de {linha.chamadas}
                  </td>
                  <td>{linha.percentual === null ? '—' : `${linha.percentual}%`}</td>
                </tr>
              ))}
            </tbody>
          </Table>
        )}
      </Card>
    </div>
  );
}

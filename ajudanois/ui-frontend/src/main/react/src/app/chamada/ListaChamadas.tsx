import { useSuspenseQuery } from '@tanstack/react-query';
import { Card, Table } from 'react-bootstrap';
import { Link } from 'react-router';
import { BadgeSituacaoChamada } from './BadgeSituacaoChamada';
import {
  caminhoAbertura,
  caminhoChamada,
  caminhoResumo,
  consultaChamadas,
  formatarData,
  ROTULOS_FORMA,
} from './api';

interface Props {
  sala: string;
  ativa: boolean;
}

/** Chamadas da sala para quem gerencia (RN011), da mais recente para a mais antiga. */
export function ListaChamadas({ sala, ativa }: Props) {
  const { data: chamadas } = useSuspenseQuery(consultaChamadas(sala));

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-3">
        <div>
          <h2 className="h5 mb-1">Chamadas</h2>
          <p className="text-secondary mb-0">
            Abra uma chamada por dia, pelo link ou manual, e acompanhe quem esteve presente.
          </p>
        </div>
        <div className="d-flex gap-2">
          <Link to={caminhoResumo(sala)} className="btn btn-outline-secondary">
            Resumo de presença
          </Link>
          {ativa && (
            <Link to={caminhoAbertura(sala)} className="btn btn-primary">
              Abrir chamada
            </Link>
          )}
        </div>
      </div>
      <Card className="shadow-sm">
        {chamadas.length === 0 ? (
          <Card.Body className="text-secondary">Nenhuma chamada aberta nesta sala ainda.</Card.Body>
        ) : (
          <Table hover responsive className="align-middle mb-0">
            <thead className="table-light">
              <tr>
                <th>Data</th>
                <th>Título</th>
                <th>Forma</th>
                <th>Presentes</th>
                <th>Situação</th>
                <th className="text-end">Ações</th>
              </tr>
            </thead>
            <tbody>
              {chamadas.map((chamada) => (
                <tr key={chamada.identificador}>
                  <td>{formatarData(chamada.dia)}</td>
                  <td>{chamada.titulo}</td>
                  <td>{ROTULOS_FORMA[chamada.forma]}</td>
                  <td>
                    {chamada.quantidadePresentes} de {chamada.quantidadeAlunos}
                  </td>
                  <td>
                    <BadgeSituacaoChamada situacao={chamada.situacao} />
                  </td>
                  <td className="text-end">
                    <Link
                      to={caminhoChamada(chamada.identificador)}
                      className="btn btn-sm btn-outline-primary"
                    >
                      Ver chamada
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        )}
      </Card>
    </div>
  );
}

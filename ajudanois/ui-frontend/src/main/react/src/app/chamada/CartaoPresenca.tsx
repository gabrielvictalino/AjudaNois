import { Badge, Card, ProgressBar, Table } from 'react-bootstrap';
import { Link } from 'react-router';
import { BadgeSituacaoChamada } from './BadgeSituacaoChamada';
import { caminhoPresencaPeloLink, formatarData, type PresencaNaSala } from './api';

interface Props {
  presenca: PresencaNaSala;
  /** Mostra o nome da sala no cabeçalho (painel "Minha presença"). */
  comNomeSala?: boolean;
}

/**
 * Percentual de presença do aluno numa sala e a lista das chamadas, com presente ou ausente
 * (RN009). Só contam as chamadas encerradas a partir da entrada dele na sala (RN010).
 */
export function CartaoPresenca({ presenca, comNomeSala = false }: Props) {
  const percentual = presenca.percentual;
  return (
    <Card className="shadow-sm mb-4">
      <Card.Header className="bg-white">
        <div className="d-flex flex-wrap justify-content-between align-items-center gap-2">
          <span className="fw-semibold">
            {comNomeSala ? presenca.nomeSala : 'Minha presença nesta sala'}
            {!presenca.naSala && (
              <Badge bg="light" text="dark" className="ms-2">
                Você saiu desta sala
              </Badge>
            )}
          </span>
          <span className="text-secondary small">
            {presenca.chamadas === 0
              ? 'Nenhuma chamada encerrada ainda'
              : `${presenca.presencas} de ${presenca.chamadas} ${presenca.chamadas === 1 ? 'chamada encerrada' : 'chamadas encerradas'}`}
          </span>
        </div>
        {percentual !== null && (
          <div className="d-flex align-items-center gap-3 mt-2">
            <ProgressBar
              now={percentual}
              className="flex-grow-1"
              aria-label="Percentual de presença"
            />
            <strong>{percentual}%</strong>
          </div>
        )}
      </Card.Header>
      {presenca.chamadasDoAluno.length === 0 ? (
        <Card.Body className="text-secondary">Nenhuma chamada para você nesta sala ainda.</Card.Body>
      ) : (
        <Table responsive size="sm" className="mb-0 align-middle">
          <thead className="table-light">
            <tr>
              <th>Data</th>
              <th>Título</th>
              <th>Presença</th>
            </tr>
          </thead>
          <tbody>
            {presenca.chamadasDoAluno.map((chamada) => (
              <tr key={chamada.identificador}>
                <td>{formatarData(chamada.dia)}</td>
                <td>{chamada.titulo}</td>
                <td>
                  {chamada.presente ? (
                    <Badge bg="success">Presente</Badge>
                  ) : chamada.situacao === 'ABERTA' ? (
                    <span className="d-inline-flex align-items-center gap-2">
                      <BadgeSituacaoChamada situacao="ABERTA" />
                      {chamada.codigo && (
                        <Link
                          to={caminhoPresencaPeloLink(chamada.codigo)}
                          className="btn btn-primary btn-sm"
                        >
                          Estou presente
                        </Link>
                      )}
                    </span>
                  ) : (
                    <Badge bg="warning" text="dark">
                      Ausente
                    </Badge>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </Table>
      )}
    </Card>
  );
}

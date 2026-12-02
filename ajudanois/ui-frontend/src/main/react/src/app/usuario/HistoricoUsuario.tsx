import { useQuery } from '@tanstack/react-query';
import { Alert, Card, Spinner, Table } from 'react-bootstrap';
import { useParams } from 'react-router';
import { mensagemErro } from '../../d5';
import { consultaUsuario } from './api';
import { CabecalhoPagina, formatarData } from './componentes';

/** F09, RN010: histórico de alterações do usuário, com data e responsável. */
export function HistoricoUsuario() {
  const email = useParams()['email'] ?? '';
  const { data, isPending, isError, error } = useQuery(consultaUsuario(email));
  const nome = data?.agregado.nome ?? email;
  // Mais recentes primeiro.
  const historico = data ? [...data.agregado.historico].reverse() : [];

  return (
    <div style={{ maxWidth: '56rem' }}>
      <CabecalhoPagina
        titulo="Histórico de alterações"
        descricao={nome}
        trilha={[
          { rotulo: nome, caminho: `/administrativo/usuario/ver/${encodeURIComponent(email)}` },
          { rotulo: 'Histórico' },
        ]}
      />
      {isPending && <Spinner animation="border" size="sm" />}
      {isError && <Alert variant="danger">{mensagemErro(error)}</Alert>}
      {data && (
        <Card className="shadow-sm">
          <Table responsive className="mb-0">
            <thead className="table-light">
              <tr>
                <th style={{ width: '10rem' }}>Data</th>
                <th>Alteração</th>
                <th>Responsável</th>
              </tr>
            </thead>
            <tbody>
              {historico.map((alteracao, indice) => (
                <tr key={indice}>
                  <td className="text-nowrap">{formatarData(alteracao.data)}</td>
                  <td>{alteracao.descricao}</td>
                  <td className="text-secondary">{alteracao.responsavel}</td>
                </tr>
              ))}
            </tbody>
          </Table>
        </Card>
      )}
    </div>
  );
}

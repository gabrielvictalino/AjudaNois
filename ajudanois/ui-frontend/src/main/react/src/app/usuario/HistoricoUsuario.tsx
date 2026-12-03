import { useSuspenseQuery } from '@tanstack/react-query';
import { Card, Table } from 'react-bootstrap';
import { useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { caminhoUsuario, consultaUsuario } from './api';
import { CabecalhoPagina } from './CabecalhoPagina';
import { formatarData } from './formatarData';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaUsuario(params['id']!));

/** F09, RN010: histórico de alterações do usuário, com data e responsável. */
export function HistoricoUsuario() {
  const email = useParams()['id'] ?? '';
  const { data } = useSuspenseQuery(consultaUsuario(email));
  const nome = data.agregado.nome ?? email;
  // Mais recentes primeiro.
  const historico = [...data.agregado.historico].reverse();

  return (
    <div style={{ maxWidth: '56rem' }}>
      <CabecalhoPagina
        titulo="Histórico de alterações"
        descricao={nome}
        trilha={[
          { rotulo: nome, caminho: caminhoUsuario(email, 'visualizacao') },
          { rotulo: 'Histórico' },
        ]}
      />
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
    </div>
  );
}

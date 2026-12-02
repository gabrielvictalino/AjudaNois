import { useQuery } from '@tanstack/react-query';
import { Table } from 'react-bootstrap';
import { useParams } from 'react-router';
import { mensagemErro } from '../../d5';
import { consultaUsuario } from './api';
import { VoltarUsuarios } from './UsuarioFuncionalidade';

/** F09, RN010: histórico de alterações do usuário, com data e responsável. */
export function HistoricoUsuario() {
  const email = useParams()['email'] ?? '';
  const { data, isPending, isError, error } = useQuery(consultaUsuario(email));

  return (
    <div>
      <h1 className="h3 mb-1">Histórico de alterações</h1>
      <p className="text-secondary mb-4">{email}</p>
      {isPending && <p>Carregando...</p>}
      {isError && <p className="text-danger">{mensagemErro(error)}</p>}
      {data && (
        <Table bordered size="sm" style={{ maxWidth: '50rem' }}>
          <thead>
            <tr>
              <th>Data</th>
              <th>Alteração</th>
              <th>Responsável</th>
            </tr>
          </thead>
          <tbody>
            {data.agregado.historico.map((alteracao, indice) => (
              <tr key={indice}>
                <td>{new Date(alteracao.data).toLocaleString('pt-BR')}</td>
                <td>{alteracao.descricao}</td>
                <td>{alteracao.responsavel}</td>
              </tr>
            ))}
          </tbody>
        </Table>
      )}
      <VoltarUsuarios />
    </div>
  );
}

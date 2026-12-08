import { Badge, Button, Table } from 'react-bootstrap';
import { Link } from 'react-router';
import type { TipoPostagemResumo } from './api';
import { Etiqueta } from './Etiqueta';
import { useMudarSituacao } from './useMudarSituacao';

interface Props {
  tipos: TipoPostagemResumo[];
}

/** Tabela dos tipos com a etiqueta colorida e as ações de cada tipo. */
export function TabelaTipos({ tipos }: Props) {
  const mudarSituacao = useMudarSituacao();

  return (
    <Table hover responsive className="align-middle mb-0">
      <thead className="table-light">
        <tr>
          <th>Tipo</th>
          <th>Descrição</th>
          <th>Situação</th>
          <th className="text-end">Ações</th>
        </tr>
      </thead>
      <tbody>
        {tipos.map((tipo) => (
          <tr key={tipo.identificador}>
            <td>
              <Link
                to={`/sala/tipo-postagem/${tipo.identificador}/visualizacao`}
                className="text-decoration-none"
                aria-label={`Ver detalhes de ${tipo.nome}`}
              >
                <Etiqueta nome={tipo.nome} cor={tipo.cor} />
              </Link>
              {tipo.doSistema && (
                <Badge bg="secondary" pill className="ms-2 fw-normal">
                  Sistema
                </Badge>
              )}
            </td>
            <td className="text-secondary">{tipo.descricao ?? '—'}</td>
            <td>
              <Badge bg={tipo.ativo ? 'success' : 'secondary'}>
                {tipo.ativo ? 'Ativo' : 'Desativado'}
              </Badge>
            </td>
            <td>
              <div className="d-flex justify-content-end flex-wrap gap-2">
                {!tipo.doSistema && (
                  <Link
                    to={`/sala/tipo-postagem/${tipo.identificador}/alteracao`}
                    className="btn btn-sm btn-outline-primary"
                  >
                    Editar
                  </Link>
                )}
                {!tipo.doSistema && (
                  <Button
                    size="sm"
                    variant={tipo.ativo ? 'outline-warning' : 'outline-success'}
                    disabled={mudarSituacao.isPending}
                    onClick={() =>
                      mudarSituacao.mutate({
                        identificador: tipo.identificador,
                        nome: tipo.nome,
                        ativar: !tipo.ativo,
                      })
                    }
                  >
                    {tipo.ativo ? 'Desativar' : 'Reativar'}
                  </Button>
                )}
                {!tipo.doSistema && (
                  <Link
                    to={`/sala/tipo-postagem/${tipo.identificador}/exclusao`}
                    className="btn btn-sm btn-outline-danger"
                  >
                    Excluir
                  </Link>
                )}
              </div>
            </td>
          </tr>
        ))}
      </tbody>
    </Table>
  );
}

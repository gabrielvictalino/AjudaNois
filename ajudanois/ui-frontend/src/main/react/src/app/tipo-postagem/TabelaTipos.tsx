import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Badge, Button, Table } from 'react-bootstrap';
import { Link } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import {
  chaveTiposPostagem,
  desativarTipo,
  reativarTipo,
  type TipoPostagemResumo,
} from './api';
import { Etiqueta } from './Etiqueta';

export type Acao = 'editar' | 'desativar' | 'reativar' | 'excluir';

interface Props {
  tipos: TipoPostagemResumo[];
  /** Botões de cada linha; cada botão só aparece quando a ação vale para o tipo. */
  acoes: Acao[];
}

/** Lista de tipos com a etiqueta colorida e os botões de cada tipo. */
export function TabelaTipos({ tipos, acoes }: Props) {
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();

  const mudarSituacao = useMutation({
    mutationFn: ({ tipo, ativar }: { tipo: TipoPostagemResumo; ativar: boolean }) =>
      ativar ? reativarTipo(tipo.identificador) : desativarTipo(tipo.identificador),
    onSuccess: (_resultado, { tipo, ativar }) => {
      publicar('sucesso', `Tipo "${tipo.nome}" ${ativar ? 'reativado' : 'desativado'}.`);
      return clienteConsultas.invalidateQueries({ queryKey: chaveTiposPostagem });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  if (tipos.length === 0) {
    return <p className="text-secondary">Nenhum tipo de postagem encontrado.</p>;
  }

  return (
    <Table bordered hover responsive className="align-middle bg-white">
      <thead>
        <tr>
          <th>Tipo</th>
          <th>Cor</th>
          <th>Descrição</th>
          <th>Situação</th>
          {acoes.length > 0 && <th>Ações</th>}
        </tr>
      </thead>
      <tbody>
        {tipos.map((tipo) => (
          <tr key={tipo.identificador}>
            <td>
              <Etiqueta nome={tipo.nome} cor={tipo.cor} />
              {tipo.doSistema && (
                <Badge bg="light" text="dark" className="ms-2 border">
                  do sistema
                </Badge>
              )}
            </td>
            <td>
              <code>{tipo.cor}</code>
            </td>
            <td>{tipo.descricao ?? <span className="text-secondary">—</span>}</td>
            <td>{tipo.ativo ? 'Ativo' : 'Desativado'}</td>
            {acoes.length > 0 && (
              <td>
                <div className="d-flex flex-wrap gap-2">
                  {acoes.includes('editar') && (
                    <Link
                      to={`/sala/tipo-postagem/${tipo.identificador}/alteracao`}
                      className="btn btn-sm btn-primary"
                    >
                      Editar
                    </Link>
                  )}
                  {acoes.includes('desativar') && tipo.ativo && !tipo.doSistema && (
                    <Button
                      size="sm"
                      variant="warning"
                      disabled={mudarSituacao.isPending}
                      onClick={() => mudarSituacao.mutate({ tipo, ativar: false })}
                    >
                      Desativar
                    </Button>
                  )}
                  {acoes.includes('reativar') && !tipo.ativo && (
                    <Button
                      size="sm"
                      variant="success"
                      disabled={mudarSituacao.isPending}
                      onClick={() => mudarSituacao.mutate({ tipo, ativar: true })}
                    >
                      Reativar
                    </Button>
                  )}
                  {acoes.includes('excluir') && !tipo.doSistema && (
                    <Link
                      to={`/sala/tipo-postagem/${tipo.identificador}/exclusao`}
                      className="btn btn-sm btn-danger"
                    >
                      Excluir
                    </Link>
                  )}
                </div>
              </td>
            )}
          </tr>
        ))}
      </tbody>
    </Table>
  );
}

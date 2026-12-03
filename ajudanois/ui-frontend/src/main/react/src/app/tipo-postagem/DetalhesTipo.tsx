import { useSuspenseQuery } from '@tanstack/react-query';
import { Badge, Button, Card } from 'react-bootstrap';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { consultaQuantidadePostagens, consultaTipo } from './api';
import { Etiqueta } from './Etiqueta';
import { useMudarSituacao } from './useMudarSituacao';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  Promise.all([
    clienteConsultas.ensureQueryData(consultaTipo(params['id']!)),
    clienteConsultas.ensureQueryData(consultaQuantidadePostagens(params['id']!)),
  ]);

/** Detalhes de um tipo de postagem, com as ações que valem para ele. */
export function DetalhesTipo() {
  const { id = '' } = useParams();
  const { data: dados } = useSuspenseQuery(consultaTipo(id));
  const { data: quantidade } = useSuspenseQuery(consultaQuantidadePostagens(id));
  const mudarSituacao = useMudarSituacao();

  const doSistema = Boolean(dados.sistema);
  const ativo = dados.ativo ?? true;

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">Tipo de postagem</h1>
      <Card className="shadow-sm" style={{ maxWidth: '40rem' }}>
        <Card.Body>
          <div className="mb-3">
            <Etiqueta nome={dados.nome} cor={dados.cor} />
            {doSistema && (
              <Badge bg="secondary" pill className="ms-2 fw-normal">
                Sistema
              </Badge>
            )}
          </div>
          <dl className="row mb-0">
            <dt className="col-sm-4">Cor</dt>
            <dd className="col-sm-8">
              <code>{dados.cor}</code>
            </dd>
            <dt className="col-sm-4">Descrição</dt>
            <dd className="col-sm-8">{dados.descricao || '—'}</dd>
            <dt className="col-sm-4">Situação</dt>
            <dd className="col-sm-8">{ativo ? 'Ativo' : 'Desativado'}</dd>
            <dt className="col-sm-4">Postagens</dt>
            <dd className="col-sm-8">{quantidade}</dd>
          </dl>
        </Card.Body>
        <Card.Footer className="bg-white d-flex flex-wrap gap-2">
          <Link to={`/sala/tipo-postagem/${id}/alteracao`} className="btn btn-primary">
            Editar
          </Link>
          {!doSistema && (
            <Button
              variant={ativo ? 'outline-warning' : 'outline-success'}
              disabled={mudarSituacao.isPending}
              onClick={() =>
                mudarSituacao.mutate({ identificador: id, nome: dados.nome, ativar: !ativo })
              }
            >
              {ativo ? 'Desativar' : 'Reativar'}
            </Button>
          )}
          {!doSistema && (
            <Link to={`/sala/tipo-postagem/${id}/exclusao`} className="btn btn-outline-danger">
              Excluir
            </Link>
          )}
        </Card.Footer>
      </Card>
    </div>
  );
}

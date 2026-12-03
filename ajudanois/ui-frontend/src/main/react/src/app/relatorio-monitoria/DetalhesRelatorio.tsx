import { useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card } from 'react-bootstrap';
import { Link, useParams, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { formatarTamanho } from '../postagem/api';
import { BadgeSituacaoRelatorio } from './BadgeSituacaoRelatorio';
import { Voltar } from './Voltar';
import {
  caminhoRelatorio,
  consultaRelatorio,
  enviarRelatorio,
  formatarDataHora,
  periodo,
  urlAnexo,
} from './api';
import { useSalvarRelatorio } from './useSalvarRelatorio';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaRelatorio(params['id']!));

/** O relatório, com as ações de quem o escreveu: editar e enviar o rascunho, excluir. */
export function DetalhesRelatorio() {
  const { id = '' } = useParams();
  const [parametros] = useSearchParams();
  const salaDaAba = parametros.get('sala');
  const { data: relatorio } = useSuspenseQuery(consultaRelatorio(id));
  const autorizacoes = relatorio.autorizacoes;
  const enviar = useSalvarRelatorio(
    () => enviarRelatorio(id),
    'Relatório enviado ao professor da sala e à coordenação.',
    caminhoRelatorio(id, 'visualizacao', salaDaAba),
  );

  const confirmarEnvio = () => {
    if (
      window.confirm(
        'Tem certeza que quer enviar o relatório? Depois de enviado, ele não pode mais ser editado.',
      )
    ) {
      enviar.mutate(undefined);
    }
  };

  if (relatorio.situacao === 'EXCLUIDO') {
    return (
      <div>
        <Voltar />
        <Alert variant="secondary">
          Relatório excluído pelo monitor em {formatarDataHora(relatorio.excluidoEm)}.
        </Alert>
      </div>
    );
  }

  return (
    <div>
      <Voltar />
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <div className="d-flex flex-wrap align-items-center gap-2 mb-1">
            <h1 className="h3 mb-0">{relatorio.titulo}</h1>
            <BadgeSituacaoRelatorio situacao={relatorio.situacao} />
          </div>
          <p className="text-secondary mb-0">
            {relatorio.salaNome} · {relatorio.monitorNome}
          </p>
        </div>
        <div className="d-flex flex-wrap gap-2">
          {autorizacoes.alterar && (
            <Link
              to={caminhoRelatorio(id, 'alteracao', salaDaAba)}
              className="btn btn-outline-primary"
            >
              Editar
            </Link>
          )}
          {autorizacoes.enviar && (
            <Button variant="primary" disabled={enviar.isPending} onClick={confirmarEnvio}>
              Enviar relatório
            </Button>
          )}
          {autorizacoes.excluir && (
            <Link
              to={caminhoRelatorio(id, 'exclusao', salaDaAba)}
              className="btn btn-outline-danger"
            >
              Excluir
            </Link>
          )}
        </div>
      </div>

      {relatorio.situacao === 'RASCUNHO' && (
        <Alert variant="warning">
          Rascunho: só você vê este relatório. Envie-o para o professor da sala e a coordenação
          lerem.
        </Alert>
      )}

      <Card className="shadow-sm">
        <Card.Body>
          <dl className="row mb-0">
            <dt className="col-sm-3">Período coberto</dt>
            <dd className="col-sm-9">{periodo(relatorio)}</dd>
            <dt className="col-sm-3">Monitor</dt>
            <dd className="col-sm-9">
              {relatorio.monitorNome}
              {relatorio.monitorNome !== relatorio.monitor && (
                <span className="text-secondary"> ({relatorio.monitor})</span>
              )}
            </dd>
            {relatorio.enviadoEm && (
              <>
                <dt className="col-sm-3">Enviado em</dt>
                <dd className="col-sm-9">{formatarDataHora(relatorio.enviadoEm)}</dd>
              </>
            )}
          </dl>
          <hr />
          <p className="mb-0" style={{ whiteSpace: 'pre-wrap' }}>
            {relatorio.texto}
          </p>
          {relatorio.anexos.length > 0 && (
            <>
              <hr />
              <h2 className="h6">Anexos</h2>
              <ul className="mb-0">
                {relatorio.anexos.map((anexo) => (
                  <li key={anexo.indice}>
                    <a
                      href={urlAnexo(relatorio.identificador, anexo.indice)}
                      target="_blank"
                      rel="noreferrer"
                    >
                      {anexo.nome}
                    </a>{' '}
                    <span className="text-secondary small">({formatarTamanho(anexo.tamanho)})</span>
                  </li>
                ))}
              </ul>
            </>
          )}
        </Card.Body>
      </Card>
    </div>
  );
}

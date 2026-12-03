import { useQuery } from '@tanstack/react-query';
import { Alert, Card, Spinner } from 'react-bootstrap';
import { Link, useParams } from 'react-router';
import { mensagemErro } from '../../d5';
import { consultaNotificacao, formatarDataHora } from './api';
import { Voltar } from './Voltar';

/** Um e-mail da caixa de saída, como a pessoa o recebeu. */
export function DetalhesNotificacao() {
  const { id = '' } = useParams();
  const email = useQuery(consultaNotificacao(id));
  const dados = email.isError ? undefined : email.data;

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">E-mail enviado</h1>
      {email.isPending && <Spinner animation="border" role="status" />}
      {email.isError && <Alert variant="danger">{mensagemErro(email.error)}</Alert>}
      {dados && (
        <Card className="shadow-sm" style={{ maxWidth: '44rem' }}>
          <Card.Header className="bg-white">
            <dl className="row mb-0 small">
              <dt className="col-sm-3">Para</dt>
              <dd className="col-sm-9">{dados.destinatario}</dd>
              <dt className="col-sm-3">Enviado em</dt>
              <dd className="col-sm-9">{formatarDataHora(dados.enviadaEm)}</dd>
              <dt className="col-sm-3">Assunto</dt>
              <dd className="col-sm-9 mb-0 fw-semibold">{dados.assunto}</dd>
            </dl>
          </Card.Header>
          <Card.Body>
            <p style={{ whiteSpace: 'pre-line' }}>{dados.texto}</p>
            <Link to={dados.link}>Abrir no AjudaNois</Link>
          </Card.Body>
        </Card>
      )}
    </div>
  );
}

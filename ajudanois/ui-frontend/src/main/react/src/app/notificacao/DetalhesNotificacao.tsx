import { useSuspenseQuery } from '@tanstack/react-query';
import { Card } from 'react-bootstrap';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { consultaNotificacao, formatarDataHora } from './api';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaNotificacao(params['id']!));

/** Um e-mail da caixa de saída, como a pessoa o recebeu. */
export function DetalhesNotificacao() {
  const { id = '' } = useParams();
  const { data: dados } = useSuspenseQuery(consultaNotificacao(id));

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">E-mail enviado</h1>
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
    </div>
  );
}

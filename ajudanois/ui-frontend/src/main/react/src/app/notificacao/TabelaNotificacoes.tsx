import { Table } from 'react-bootstrap';
import { Link } from 'react-router';
import { formatarDataHora, type NotificacaoResumo } from './api';

interface Props {
  notificacoes: NotificacaoResumo[];
}

/** E-mails da caixa de saída, do mais recente para o mais antigo. */
export function TabelaNotificacoes({ notificacoes }: Props) {
  return (
    <Table hover responsive className="align-middle mb-0">
      <thead className="table-light">
        <tr>
          <th>Enviado em</th>
          <th>Para</th>
          <th>Assunto</th>
          <th className="text-end">Ações</th>
        </tr>
      </thead>
      <tbody>
        {notificacoes.map((email) => (
          <tr key={email.identificador}>
            <td className="text-nowrap">{formatarDataHora(email.enviadaEm)}</td>
            <td>{email.destinatario}</td>
            <td>{email.assunto}</td>
            <td className="text-end">
              <Link
                to={`/comunicacao/notificacoes/caixa-de-saida/${email.identificador}`}
                className="btn btn-sm btn-outline-primary"
                aria-label={`Ler o e-mail "${email.assunto}" para ${email.destinatario}`}
              >
                Ler
              </Link>
            </td>
          </tr>
        ))}
      </tbody>
    </Table>
  );
}

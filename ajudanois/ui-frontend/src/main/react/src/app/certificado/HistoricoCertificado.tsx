import { Card, Table } from 'react-bootstrap';
import { formatarDataHora, type EventoCertificado, type TipoEvento } from './api';

const ROTULOS: Record<TipoEvento, string> = {
  GERACAO: 'Geração',
  APROVACAO: 'Aprovação',
  RECUSA: 'Recusa',
  REABERTURA: 'Reabertura',
  REEMISSAO: 'Reemissão',
  CANCELAMENTO: 'Cancelamento',
};

/** RN016: o histórico, visível ao professor da matéria e à coordenação. */
export function HistoricoCertificado({ historico }: { historico: EventoCertificado[] }) {
  return (
    <Card className="shadow-sm mb-4">
      <Card.Header className="bg-body fw-semibold">Histórico</Card.Header>
      <Table responsive className="mb-0">
        <thead>
          <tr>
            <th>O que aconteceu</th>
            <th>Quando</th>
            <th>Responsável</th>
          </tr>
        </thead>
        <tbody>
          {historico.map((evento, indice) => (
            <tr key={indice}>
              <td>{ROTULOS[evento.tipo]}</td>
              <td>{formatarDataHora(evento.data)}</td>
              <td>{evento.responsavel}</td>
            </tr>
          ))}
        </tbody>
      </Table>
    </Card>
  );
}

import { Table } from 'react-bootstrap';
import { formatarMedia, type Disciplina } from './api';

/** Disciplinas aprovadas de um envio, com código, nome e média. */
export function TabelaDisciplinas({ disciplinas }: { disciplinas: Disciplina[] }) {
  return (
    <Table responsive hover className="mb-0 align-middle">
      <thead className="table-light">
        <tr>
          <th scope="col" style={{ width: '8rem' }}>
            Código
          </th>
          <th scope="col">Disciplina</th>
          <th scope="col" className="text-end" style={{ width: '7rem' }}>
            Média
          </th>
        </tr>
      </thead>
      <tbody>
        {disciplinas.map((disciplina) => (
          <tr key={disciplina.codigo}>
            <td>
              <code>{disciplina.codigo}</code>
            </td>
            <td>{disciplina.nome}</td>
            <td className="text-end">{formatarMedia(disciplina.media)}</td>
          </tr>
        ))}
      </tbody>
    </Table>
  );
}

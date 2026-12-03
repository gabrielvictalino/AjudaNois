import type { ReactNode } from 'react';
import { Table } from 'react-bootstrap';
import { Link } from 'react-router';
import { caminhoParticipantes, caminhoSala, type SalaResumo } from './api';
import { BadgeSituacao } from './BadgeSituacao';

interface Props {
  salas: SalaResumo[];
  /** Professor ou coordenação: vê a ocupação de monitores (RN005) e os atalhos de gestão. */
  gestor: boolean;
  /** Ações extras de cada linha (por exemplo, restaurar nas excluídas). */
  acoes?: (sala: SalaResumo) => ReactNode;
}

/** Tabela das salas com a matéria, a ocupação e os links de cada sala. */
export function TabelaSalas({ salas, gestor, acoes }: Props) {
  return (
    <Table hover responsive className="align-middle mb-0">
      <thead className="table-light">
        <tr>
          <th>Sala</th>
          <th>Matéria</th>
          <th className="text-center">Alunos</th>
          {gestor && <th className="text-center">Monitores</th>}
          <th>Situação</th>
          <th className="text-end">Ações</th>
        </tr>
      </thead>
      <tbody>
        {salas.map((sala) => (
          <tr key={sala.identificador}>
            <td>
              {sala.situacao === 'EXCLUIDA' ? (
                <span className="fw-semibold">{sala.nome}</span>
              ) : (
                <Link
                  to={caminhoSala(sala.identificador)}
                  className="fw-semibold text-decoration-none"
                >
                  {sala.nome}
                </Link>
              )}
            </td>
            <td>
              <span className="text-secondary">{sala.materiaCodigo}</span> · {sala.materiaNome}
            </td>
            <td className="text-center">{sala.quantidadeAlunos}</td>
            {gestor && (
              <td className="text-center">
                {sala.quantidadeMonitores} de {sala.maximoMonitores}
              </td>
            )}
            <td>
              <BadgeSituacao situacao={sala.situacao} />
            </td>
            <td>
              <div className="d-flex justify-content-end flex-wrap gap-2">
                {sala.situacao !== 'EXCLUIDA' && (
                  <Link
                    to={caminhoSala(sala.identificador)}
                    className="btn btn-sm btn-outline-primary"
                  >
                    Abrir
                  </Link>
                )}
                {gestor && sala.situacao !== 'EXCLUIDA' && (
                  <Link
                    to={caminhoParticipantes(sala.identificador)}
                    className="btn btn-sm btn-outline-secondary"
                  >
                    Pessoas
                  </Link>
                )}
                {gestor && sala.situacao === 'ATIVA' && (
                  <Link
                    to={`/administrativo/sala/${encodeURIComponent(sala.identificador)}/alteracao`}
                    className="btn btn-sm btn-outline-secondary"
                  >
                    Editar
                  </Link>
                )}
                {acoes?.(sala)}
              </div>
            </td>
          </tr>
        ))}
      </tbody>
    </Table>
  );
}

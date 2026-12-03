import { Table } from 'react-bootstrap';
import { Link } from 'react-router';
import { BadgeSituacao } from '../processo-seletivo/BadgeSituacao';
import { caminhoProcesso, formatarData } from '../processo-seletivo/api';
import {
  caminhoFormularioInscricao,
  caminhoMinhaInscricao,
  type ProcessoDoAluno,
} from './api';
import { BadgeSituacaoAluno } from './BadgeSituacaoAluno';

/** Pode se inscrever: inscrições abertas e nenhuma inscrição dele no processo, ou só a cancelada. */
export const podeSeInscrever = (processo: ProcessoDoAluno) =>
  processo.situacao === 'INSCRICOES_ABERTAS' &&
  (!processo.minhaInscricao || processo.minhaInscricao.situacao === 'CANCELADO');

export function TabelaProcessosAbertos({ processos }: { processos: ProcessoDoAluno[] }) {
  return (
    <Table hover responsive className="align-middle mb-0">
      <thead className="table-light">
        <tr>
          <th>Processo</th>
          <th>Matéria</th>
          <th>Inscrições</th>
          <th>Nota mínima</th>
          <th>Situação</th>
          <th>Minha inscrição</th>
          <th className="text-end">Ação</th>
        </tr>
      </thead>
      <tbody>
        {processos.map((processo) => (
          <tr key={processo.identificador}>
            <td>
              <Link to={caminhoProcesso(processo.identificador)}>{processo.titulo}</Link>
              <div className="small text-secondary">
                {processo.semestre} · {processo.vagas} vaga(s)
              </div>
            </td>
            <td>
              {processo.materiaCodigo} - {processo.materiaNome}
            </td>
            <td>
              {formatarData(processo.inicio)} a {formatarData(processo.fim)}
            </td>
            <td>{processo.notaMinima ?? '—'}</td>
            <td>
              <BadgeSituacao situacao={processo.situacao} />
            </td>
            <td>
              {processo.minhaInscricao ? (
                <BadgeSituacaoAluno situacao={processo.minhaInscricao.situacao} />
              ) : (
                <span className="text-secondary">—</span>
              )}
            </td>
            <td className="text-end text-nowrap">
              {processo.minhaInscricao && (
                <Link
                  to={caminhoMinhaInscricao(processo.minhaInscricao.identificador)}
                  className="btn btn-sm btn-outline-primary me-2"
                >
                  Ver inscrição
                </Link>
              )}
              {podeSeInscrever(processo) && (
                <Link
                  to={caminhoFormularioInscricao(processo.identificador)}
                  className="btn btn-sm btn-primary"
                >
                  {processo.minhaInscricao ? 'Inscrever-se de novo' : 'Inscrever-se'}
                </Link>
              )}
            </td>
          </tr>
        ))}
      </tbody>
    </Table>
  );
}

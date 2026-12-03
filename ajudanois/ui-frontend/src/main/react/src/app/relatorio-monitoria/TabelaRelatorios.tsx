import { Table } from 'react-bootstrap';
import { Link } from 'react-router';
import { BadgeSituacaoRelatorio } from './BadgeSituacaoRelatorio';
import { caminhoRelatorio, formatarDataHora, periodo, type RelatorioResumo } from './api';

interface Props {
  relatorios: RelatorioResumo[];
  /** Sala da aba de onde a lista é vista; sem ela, mostra a coluna da sala. */
  sala?: string;
}

/** Lista de relatórios. O excluído aparece só como "Relatório excluído pelo monitor em [data]". */
export function TabelaRelatorios({ relatorios, sala }: Props) {
  return (
    <Table hover responsive className="align-middle mb-0">
      <thead className="table-light">
        <tr>
          <th>Relatório</th>
          {!sala && <th>Sala</th>}
          <th>Monitor</th>
          <th>Período</th>
          <th>Situação</th>
          <th className="text-end">Ações</th>
        </tr>
      </thead>
      <tbody>
        {relatorios.map((relatorio) =>
          relatorio.situacao === 'EXCLUIDO' ? (
            <tr key={relatorio.identificador}>
              <td colSpan={sala ? 3 : 4} className="text-secondary fst-italic">
                Relatório excluído pelo monitor em {formatarDataHora(relatorio.excluidoEm)}
              </td>
              <td>
                <BadgeSituacaoRelatorio situacao={relatorio.situacao} />
              </td>
              <td />
            </tr>
          ) : (
            <tr key={relatorio.identificador}>
              <td>
                <div className="fw-semibold">{relatorio.titulo}</div>
                {relatorio.enviadoEm && (
                  <div className="small text-secondary">
                    Enviado em {formatarDataHora(relatorio.enviadoEm)}
                  </div>
                )}
              </td>
              {!sala && <td>{relatorio.salaNome}</td>}
              <td>{relatorio.monitorNome}</td>
              <td className="text-nowrap">{periodo(relatorio)}</td>
              <td>
                <BadgeSituacaoRelatorio situacao={relatorio.situacao} />
              </td>
              <td className="text-end">
                <Link
                  to={caminhoRelatorio(relatorio.identificador, 'visualizacao', sala)}
                  className="btn btn-sm btn-outline-primary"
                >
                  Abrir
                </Link>
              </td>
            </tr>
          ),
        )}
      </tbody>
    </Table>
  );
}

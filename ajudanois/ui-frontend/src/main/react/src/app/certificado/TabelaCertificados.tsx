import { Table } from 'react-bootstrap';
import { Link } from 'react-router';
import { BadgeSituacaoCertificado } from './BadgeSituacaoCertificado';
import { caminhoCertificado, type CertificadoResumo, textoHoras } from './api';

interface Props {
  certificados: CertificadoResumo[];
  /** Professor e coordenação veem a coluna do monitor; o monitor vê só os seus. */
  comMonitor: boolean;
}

export function TabelaCertificados({ certificados, comMonitor }: Props) {
  return (
    <Table responsive hover className="align-middle mb-0">
      <thead>
        <tr>
          {comMonitor && <th>Monitor</th>}
          <th>Matéria</th>
          <th>Semestre</th>
          <th>Situação</th>
          <th>Horas</th>
          <th>Código</th>
          <th className="text-end">
            <span className="visually-hidden">Ações</span>
          </th>
        </tr>
      </thead>
      <tbody>
        {certificados.map((certificado) => (
          <tr key={certificado.identificador}>
            {comMonitor && <td>{certificado.monitorNome}</td>}
            <td>{certificado.materia}</td>
            <td>{certificado.semestre}</td>
            <td>
              <BadgeSituacaoCertificado situacao={certificado.situacao} doMonitor={!comMonitor} />
              {certificado.versao > 1 && (
                <span className="text-secondary small ms-2">versão {certificado.versao}</span>
              )}
            </td>
            <td>{certificado.horas === 0 ? 'Sem horas' : textoHoras(certificado.horas)}</td>
            <td>
              {certificado.codigo ?? <span className="text-secondary">ainda sem código</span>}
            </td>
            <td className="text-end">
              <Link
                to={caminhoCertificado(certificado.identificador, 'visualizacao')}
                className="btn btn-sm btn-outline-primary"
              >
                Abrir
              </Link>
            </td>
          </tr>
        ))}
      </tbody>
    </Table>
  );
}

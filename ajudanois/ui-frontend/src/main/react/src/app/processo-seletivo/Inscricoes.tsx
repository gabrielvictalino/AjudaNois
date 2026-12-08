import { useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Card, Table } from 'react-bootstrap';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { caminhoAvaliacao, caminhoProcesso, consultaInscricoes, formatarDataHora } from './api';
import { BadgeInscricao } from './BadgeInscricao';
import { BadgeSituacao } from './BadgeSituacao';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaInscricoes(params['id']!));

/** Candidatos do processo, na ordem de inscrição; os reprovados formam a lista de espera. */
export function Inscricoes() {
  const { id = '' } = useParams();
  const { data: inscricoes } = useSuspenseQuery(consultaInscricoes(id));
  const avaliando = inscricoes.situacao === 'EM_AVALIACAO';
  return (
    <div>
      <Voltar para={caminhoProcesso(id)} rotulo={inscricoes.titulo} />
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <h1 className="h3 mb-0">Candidatos</h1>
        <div className="d-flex gap-2 align-items-center">
          <BadgeSituacao situacao={inscricoes.situacao} />
          <span className="text-secondary">
            {inscricoes.vagasPreenchidas}/{inscricoes.vagas} vagas preenchidas
          </span>
        </div>
      </div>
      {!avaliando && inscricoes.situacao !== 'FINALIZADO' && (
        <Alert variant="info">A avaliação começa quando as inscrições terminam.</Alert>
      )}
      <Card className="shadow-sm">
        <Card.Body className="p-0">
          {inscricoes.candidatos.length === 0 && (
            <p className="text-secondary p-4 mb-0">Nenhum candidato ainda.</p>
          )}
          {inscricoes.candidatos.length > 0 && (
            <Table hover responsive className="align-middle mb-0">
              <thead className="table-light">
                <tr>
                  <th>Aluno</th>
                  <th>Matrícula</th>
                  <th>Inscrito em</th>
                  <th>Situação</th>
                  <th>Salas</th>
                  <th className="text-end">Ações</th>
                </tr>
              </thead>
              <tbody>
                {inscricoes.candidatos.map((candidato) => (
                  <tr key={candidato.inscricao}>
                    <td>
                      {candidato.aluno.nome}
                      <div className="small text-secondary">{candidato.aluno.email}</div>
                    </td>
                    <td>{candidato.matricula ?? '—'}</td>
                    <td>{formatarDataHora(candidato.inscritaEm)}</td>
                    <td>
                      <BadgeInscricao situacao={candidato.situacao} />
                    </td>
                    <td>{candidato.salas.join(', ') || '—'}</td>
                    <td className="text-end">
                      <Link
                        to={caminhoAvaliacao(id, candidato.inscricao)}
                        className="btn btn-sm btn-outline-primary"
                      >
                        {avaliando && candidato.situacao === 'INSCRITA'
                          ? 'Avaliar'
                          : 'Ver respostas'}
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </Table>
          )}
        </Card.Body>
      </Card>
    </div>
  );
}

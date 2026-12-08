import { useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Col, Form, Row, Table } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { useParams, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import {
  aprovarCandidato,
  caminhoInscricoes,
  consultaCandidato,
  formatarData,
  formatarDataHora,
  reprovarCandidato,
} from './api';
import { BadgeInscricao } from './BadgeInscricao';
import { useAcao } from './useAcao';
import { Voltar } from './Voltar';
import { caminhoArquivo } from '../inscricao/api';

export const loader = ({ params, request }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(
    consultaCandidato(params['id']!, new URL(request.url).searchParams.get('inscricao') ?? ''),
  );

/**
 * Avaliação de um candidato (RN010 a RN014): respostas, histórico acadêmico e, para aprovar, as salas
 * em que ele vai ser monitor.
 */
export function Avaliacao() {
  const { id = '' } = useParams();
  const [parametros] = useSearchParams();
  const inscricao = parametros.get('inscricao') ?? '';
  const { data: candidato } = useSuspenseQuery(consultaCandidato(id, inscricao));
  const { register, handleSubmit } = useForm<{ salas: string[] }>({
    values: { salas: candidato.salas.length === 1 ? [candidato.salas[0].identificador] : [] },
  });
  const aprovar = useAcao(
    (salas: string[]) => aprovarCandidato(id, inscricao, salas),
    `${candidato.aluno.nome} aprovado como monitor.`,
    () => caminhoInscricoes(id),
  );
  const reprovar = useAcao(
    () => reprovarCandidato(id, inscricao),
    `${candidato.aluno.nome} foi para a lista de espera.`,
    () => caminhoInscricoes(id),
  );
  const podeAvaliar =
    candidato.autorizacoes.avaliar &&
    candidato.situacao === 'EM_AVALIACAO' &&
    candidato.situacaoInscricao === 'INSCRITA';
  const historico = candidato.historico;

  return (
    <div>
      <Voltar para={caminhoInscricoes(id)} rotulo="Candidatos" />
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-4">
        <div>
          <h1 className="h3 mb-1">{candidato.aluno.nome}</h1>
          <p className="text-secondary mb-0">
            {candidato.aluno.email} · matrícula {candidato.matricula ?? '—'} · inscrito em{' '}
            {formatarDataHora(candidato.inscritaEm)}
          </p>
        </div>
        <BadgeInscricao situacao={candidato.situacaoInscricao} />
      </div>

      <Row className="g-3">
        <Col lg={7}>
          <Card className="shadow-sm h-100">
            <Card.Header className="bg-white fw-semibold">
              Respostas (formulário versão {candidato.versaoFormulario})
            </Card.Header>
            <Card.Body>
              {candidato.respostas.map((resposta) => (
                <div key={resposta.numero} className="mb-3">
                  <div className="fw-semibold">
                    {resposta.numero}. {resposta.enunciado}
                  </div>
                  <div>
                    {resposta.valores.length > 0 && resposta.tipo === 'ENVIO_ARQUIVO' ? (
                      <a
                        href={caminhoArquivo(candidato.inscricao, resposta.numero)}
                        target="_blank"
                        rel="noreferrer"
                      >
                        {resposta.valores[0]}
                      </a>
                    ) : resposta.valores.length > 0 ? (
                      resposta.valores.join(', ')
                    ) : (
                      <span className="text-secondary">Sem resposta</span>
                    )}
                  </div>
                </div>
              ))}
            </Card.Body>
          </Card>
        </Col>
        <Col lg={5}>
          <Card className="shadow-sm h-100">
            <Card.Header className="bg-white fw-semibold">Histórico acadêmico</Card.Header>
            <Card.Body>
              {!historico && <p className="text-secondary mb-0">O aluno não enviou o histórico.</p>}
              {historico && (
                <>
                  <p className="small text-secondary">
                    Semestre {historico.semestre}, enviado em {formatarData(historico.enviadoEm)}
                    {!historico.valeNoSemestre && ' (não é do semestre atual)'}
                  </p>
                  <p>
                    Média na matéria: <strong>{historico.mediaNaMateria ?? 'não cursou'}</strong>
                  </p>
                  <Table size="sm" className="mb-0">
                    <tbody>
                      {historico.disciplinas.map((disciplina) => (
                        <tr key={disciplina.codigo}>
                          <td>{disciplina.codigo}</td>
                          <td>{disciplina.nome}</td>
                          <td className="text-end">{disciplina.media}</td>
                        </tr>
                      ))}
                    </tbody>
                  </Table>
                </>
              )}
            </Card.Body>
          </Card>
        </Col>
        {candidato.situacaoInscricao === 'APROVADA' && (
          <Col xs={12}>
            <Alert variant="success" className="mb-0">
              Monitor nas salas: {candidato.salasAlocadas.join(', ')}
            </Alert>
          </Col>
        )}
        {podeAvaliar && (
          <Col xs={12}>
            <Card className="shadow-sm">
              <Card.Header className="bg-white fw-semibold">
                Avaliação ({candidato.vagasPreenchidas}/{candidato.vagas} vagas preenchidas)
              </Card.Header>
              <Card.Body>
                <Form
                  noValidate
                  onSubmit={handleSubmit((campos) =>
                    aprovar.mutate([campos.salas].flat().filter(Boolean)),
                  )}
                >
                  <fieldset className="mb-3">
                    <legend className="form-label fs-6">Salas em que vai ser monitor</legend>
                    <Form.Text className="d-block mb-2">
                      Cada sala marcada ocupa uma vaga.
                    </Form.Text>
                    {candidato.salas.map((sala) => (
                      <Form.Check
                        key={sala.identificador}
                        id={`sala-${sala.identificador}`}
                        value={sala.identificador}
                        disabled={!sala.ativa || sala.monitores >= sala.maximoMonitores}
                        label={`${sala.nome} (${sala.monitores}/${sala.maximoMonitores} monitores)`}
                        {...register('salas')}
                      />
                    ))}
                  </fieldset>
                  <div className="d-flex gap-2">
                    <Button type="submit" variant="success" disabled={aprovar.isPending}>
                      Aprovar
                    </Button>
                    <Button
                      variant="outline-secondary"
                      disabled={reprovar.isPending}
                      onClick={() => reprovar.mutate(undefined)}
                    >
                      Lista de espera
                    </Button>
                  </div>
                </Form>
              </Card.Body>
            </Card>
          </Col>
        )}
      </Row>
    </div>
  );
}

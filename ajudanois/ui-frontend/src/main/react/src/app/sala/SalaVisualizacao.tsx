import { Button, Card, Col, Row } from 'react-bootstrap';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { caminhoParticipantes, consultaSala, formatarData } from './api';
import { CabecalhoSala } from './CabecalhoSala';
import { useAcoesSala } from './useAcoesSala';

const PAPEIS = {
  PROFESSOR: 'Você é professor desta sala.',
  MONITOR: 'Você é monitor desta sala.',
  ALUNO: 'Você é aluno desta sala.',
  COORDENACAO: 'Você vê esta sala como coordenação.',
};

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaSala(params['id']!));

/**
 * Página da sala (visão geral): cabeçalho com nome, matéria, professores e monitores, as abas da
 * sala e as ações que valem para quem está logado.
 */
export function SalaVisualizacao() {
  const { id = '' } = useParams();
  const acoes = useAcoesSala();

  return (
    <CabecalhoSala id={id}>
      {(sala) => {
        const pedido = { identificador: id, nome: sala.nome };
        const a = sala.autorizacoes;
        return (
          <Row className="g-4">
            <Col lg={8}>
              <Card className="shadow-sm">
                <Card.Header className="bg-white fw-semibold">Sobre a sala</Card.Header>
                <Card.Body>
                  <p className="text-secondary">{PAPEIS[sala.papel]}</p>
                  <dl className="row mb-0">
                    <dt className="col-sm-4">Descrição</dt>
                    <dd className="col-sm-8">{sala.descricao || '—'}</dd>
                    <dt className="col-sm-4">Criada por</dt>
                    <dd className="col-sm-8">{sala.criadaPor.nome}</dd>
                    <dt className="col-sm-4">Alunos</dt>
                    <dd className="col-sm-8">{sala.alunos.length}</dd>
                    {a.gerenciar && (
                      <>
                        <dt className="col-sm-4">Monitores</dt>
                        <dd className="col-sm-8">
                          {sala.monitores.length} de no máximo {sala.maximoMonitores}
                          {sala.maximoMonitores !== null &&
                            sala.monitores.length > sala.maximoMonitores &&
                            ' (acima do máximo: novas alocações bloqueadas)'}
                        </dd>
                        <dt className="col-sm-4">Código de convite</dt>
                        <dd className="col-sm-8">
                          <code className="fs-6">{sala.codigoConvite}</code>{' '}
                          <Link to={caminhoParticipantes(id)} className="small">
                            QR Code e convites
                          </Link>
                        </dd>
                      </>
                    )}
                    {sala.situacao === 'EXCLUIDA' && (
                      <>
                        <dt className="col-sm-4">Excluída em</dt>
                        <dd className="col-sm-8">
                          {formatarData(sala.excluidaEm)} (pode ser restaurada até{' '}
                          {formatarData(sala.prazoRestauracao)})
                        </dd>
                      </>
                    )}
                  </dl>
                </Card.Body>
                <Card.Footer className="bg-white d-flex flex-wrap gap-2">
                  {(a.convidar || a.removerAluno || a.gerarCodigo) && (
                    <Link to={caminhoParticipantes(id)} className="btn btn-outline-primary">
                      Pessoas da sala
                    </Link>
                  )}
                  {a.alterar && (
                    <Link
                      to={`/administrativo/sala/${encodeURIComponent(id)}/alteracao`}
                      className="btn btn-primary"
                    >
                      Editar
                    </Link>
                  )}
                  {a.arquivar && (
                    <Button
                      variant="outline-warning"
                      disabled={acoes.pendente}
                      onClick={() => acoes.arquivar(pedido, true)}
                    >
                      Arquivar sala
                    </Button>
                  )}
                  {a.desarquivar && (
                    <Button
                      variant="outline-success"
                      disabled={acoes.pendente}
                      onClick={() => acoes.arquivar(pedido, false)}
                    >
                      Desarquivar sala
                    </Button>
                  )}
                  {a.restaurar && (
                    <Button
                      variant="outline-success"
                      disabled={acoes.pendente}
                      onClick={() => acoes.restaurar(pedido)}
                    >
                      Restaurar sala
                    </Button>
                  )}
                  {a.excluir && (
                    <Link
                      to={`/administrativo/sala/${encodeURIComponent(id)}/exclusao`}
                      className="btn btn-outline-danger"
                    >
                      Excluir sala
                    </Link>
                  )}
                  {a.sair && (
                    <Button
                      variant="outline-danger"
                      disabled={acoes.pendente}
                      onClick={() => acoes.sair(pedido)}
                    >
                      Sair da sala
                    </Button>
                  )}
                </Card.Footer>
              </Card>
            </Col>
            <Col lg={4}>
              <Card className="shadow-sm">
                <Card.Header className="bg-white fw-semibold">Por onde começar</Card.Header>
                <Card.Body className="small">
                  Use as abas acima para ir ao mural, às atividades, à presença, ao chat e às outras
                  páginas da sala.
                </Card.Body>
              </Card>
            </Col>
          </Row>
        );
      }}
    </CabecalhoSala>
  );
}

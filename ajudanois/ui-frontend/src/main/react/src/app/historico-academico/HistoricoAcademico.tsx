import { useQuery } from '@tanstack/react-query';
import { Alert, Badge, Card, Spinner } from 'react-bootstrap';
import { Link } from 'react-router';
import { mensagemErro } from '../../d5';
import { consultaHistorico, formatarDataHora } from './api';
import { TabelaDisciplinas } from './TabelaDisciplinas';
import { CAMINHO_CONFERENCIA, CAMINHO_ENVIO } from './Voltar';

/**
 * Página do menu "Histórico acadêmico" (F03): mostra o histórico confirmado do aluno, avisa quando
 * há um envio aguardando conferência e convida a enviar o PDF quando ainda não há histórico válido
 * no semestre atual (RN001).
 */
export function HistoricoAcademico() {
  const consulta = useQuery(consultaHistorico());
  const historico = consulta.data;

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Histórico acadêmico</h1>
          <p className="text-secondary mb-0">
            Para se inscrever nos processos seletivos de monitoria, envie a cada semestre o PDF do
            histórico emitido pela instituição. O sistema guarda as disciplinas aprovadas, com as
            médias.
          </p>
        </div>
        {historico?.confirmado && (
          <Link to={CAMINHO_ENVIO} className="btn btn-primary">
            Enviar novo histórico
          </Link>
        )}
      </div>

      {consulta.isPending && <Spinner animation="border" role="status" />}
      {consulta.isError && <Alert variant="danger">{mensagemErro(consulta.error)}</Alert>}

      {historico?.pendente && (
        <Alert variant="warning" className="d-flex flex-wrap justify-content-between align-items-center gap-2">
          <span>
            O histórico enviado em {formatarDataHora(historico.pendente.enviadoEm)} aguarda a sua
            conferência. Ele só passa a valer depois que você confirmar as disciplinas.
          </span>
          <Link to={CAMINHO_CONFERENCIA} className="btn btn-warning btn-sm">
            Conferir disciplinas
          </Link>
        </Alert>
      )}

      {historico && !historico.confirmado && (
        <Card className="shadow-sm" style={{ maxWidth: '40rem' }}>
          <Card.Body>
            <Card.Title as="h2" className="h5">
              Você ainda não enviou o histórico
            </Card.Title>
            <p className="text-secondary">
              Envie o PDF do histórico do semestre {historico.semestreAtual}. Ele precisa ter texto
              selecionável (não vale foto nem digitalização) e ser da sua matrícula.
            </p>
            <Link to={CAMINHO_ENVIO} className="btn btn-primary">
              Enviar histórico
            </Link>
          </Card.Body>
        </Card>
      )}

      {historico?.confirmado && (
        <Card className="shadow-sm">
          <Card.Header className="bg-white d-flex flex-wrap justify-content-between align-items-center gap-2">
            <div>
              <span className="fw-semibold">Semestre {historico.confirmado.semestre}</span>
              <span className="text-secondary small ms-2">
                enviado em {formatarDataHora(historico.confirmado.enviadoEm)} ·{' '}
                {historico.confirmado.formato}
              </span>
            </div>
            {historico.valeNoSemestreAtual ? (
              <Badge bg="success">Válido neste semestre</Badge>
            ) : (
              <Badge bg="warning" text="dark">
                Vencido: envie o histórico de {historico.semestreAtual}
              </Badge>
            )}
          </Card.Header>
          <Card.Body className="p-0">
            <TabelaDisciplinas disciplinas={historico.confirmado.disciplinas} />
          </Card.Body>
          <Card.Footer className="bg-white text-secondary small">
            {historico.confirmado.disciplinas.length} disciplina(s) aprovada(s).
          </Card.Footer>
        </Card>
      )}
    </div>
  );
}

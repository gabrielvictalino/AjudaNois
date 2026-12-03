import { useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Col, Row } from 'react-bootstrap';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { BadgeSituacaoCertificado } from './BadgeSituacaoCertificado';
import { HistoricoCertificado } from './HistoricoCertificado';
import { PreviaDoAval } from './PreviaDoAval';
import { Voltar } from './Voltar';
import {
  cancelarCertificado,
  caminhoCertificado,
  caminhoPdf,
  CAMINHO_PESQUISA,
  consultaCertificado,
  formatarData,
  reabrirCertificado,
  reemitirCertificado,
  textoHoras,
} from './api';
import { useAcaoCertificado } from './useAcaoCertificado';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaCertificado(params['id']!));

/** O certificado, com as ações de quem dá o aval, da coordenação e do monitor. */
export function DetalhesCertificado() {
  const { id = '' } = useParams();
  const { data: certificado } = useSuspenseQuery(consultaCertificado(id));
  const autorizacoes = certificado.autorizacoes;
  const doMonitor = !autorizacoes.verHistorico;
  const aqui = caminhoCertificado(id, 'visualizacao');

  const reabrir = useAcaoCertificado(
    () => reabrirCertificado(id),
    'Certificado reaberto: voltou a aguardar o aval.',
    aqui,
  );
  const reemitir = useAcaoCertificado(
    () => reemitirCertificado(id),
    'Certificado reemitido com novo código.',
    (resultado) => caminhoCertificado(resultado.identificador, 'visualizacao'),
  );
  const cancelar = useAcaoCertificado(
    () => cancelarCertificado(id),
    'Certificado cancelado.',
    aqui,
  );
  const ocupado = reabrir.isPending || reemitir.isPending || cancelar.isPending;

  const confirmar = (pergunta: string, acao: () => void) => {
    if (window.confirm(pergunta)) acao();
  };

  return (
    <div>
      <Voltar />
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">
            Certificado de {certificado.materia}{' '}
            <BadgeSituacaoCertificado situacao={certificado.situacao} doMonitor={doMonitor} />
          </h1>
          <p className="text-secondary mb-0">
            {certificado.monitorNome} · semestre {certificado.semestre} · versão{' '}
            {certificado.versao}
          </p>
        </div>
        <div className="d-flex flex-wrap gap-2">
          {autorizacoes.baixar && (
            <a href={caminhoPdf(id)} target="_blank" rel="noreferrer" className="btn btn-primary">
              Baixar PDF
            </a>
          )}
          {autorizacoes.aprovar && (
            <Link to={caminhoCertificado(id, 'aprovacao')} className="btn btn-success">
              Aprovar
            </Link>
          )}
          {autorizacoes.recusar && (
            <Link to={caminhoCertificado(id, 'recusa')} className="btn btn-outline-danger">
              Recusar
            </Link>
          )}
          {autorizacoes.reabrir && (
            <Button
              variant="outline-primary"
              disabled={ocupado}
              onClick={() =>
                confirmar(
                  'Tem certeza que quer reabrir o certificado? Ele volta a aguardar o aval.',
                  () => reabrir.mutate(undefined),
                )
              }
            >
              Reabrir
            </Button>
          )}
          {autorizacoes.reemitir && (
            <Button
              variant="outline-primary"
              disabled={ocupado}
              onClick={() =>
                confirmar(
                  'Tem certeza que quer reemitir o certificado? Esta versão será cancelada e uma nova sairá com novo código, a assinatura e as horas atuais.',
                  () => reemitir.mutate(undefined),
                )
              }
            >
              Reemitir
            </Button>
          )}
          {autorizacoes.cancelar && (
            <Button
              variant="outline-danger"
              disabled={ocupado}
              onClick={() =>
                confirmar(
                  'Tem certeza que quer cancelar o certificado? O download fica bloqueado e a vaga de horas do monitor é liberada.',
                  () => cancelar.mutate(undefined),
                )
              }
            >
              Cancelar certificado
            </Button>
          )}
        </div>
      </div>

      {certificado.situacao === 'AGUARDANDO_AVAL' && doMonitor && (
        <Alert variant="warning">
          O certificado está em análise: aguarda o aval do professor da matéria ou da coordenação.
        </Alert>
      )}
      {certificado.situacao === 'RECUSADO' && (
        <Alert variant="danger">
          <strong>Certificado recusado.</strong> Motivo: {certificado.justificativaRecusa}
        </Alert>
      )}
      {certificado.situacao === 'CANCELADO' && (
        <Alert variant="secondary">
          Este certificado foi cancelado e não pode mais ser baixado.
        </Alert>
      )}
      {certificado.previaAval && (
        <PreviaDoAval previa={certificado.previaAval} monitor={certificado.monitorNome} />
      )}

      <Card className="shadow-sm mb-4">
        <Card.Body>
          <Row as="dl" className="mb-0">
            <Col as="dt" sm={4}>
              Monitor
            </Col>
            <Col as="dd" sm={8}>
              {certificado.monitorNome} ({certificado.monitor})
            </Col>
            <Col as="dt" sm={4}>
              Matéria
            </Col>
            <Col as="dd" sm={8}>
              {certificado.materia}
            </Col>
            <Col as="dt" sm={4}>
              Semestre
            </Col>
            <Col as="dd" sm={8}>
              {certificado.semestre}
            </Col>
            <Col as="dt" sm={4}>
              Salas em que atuou
            </Col>
            <Col as="dd" sm={8}>
              {certificado.salas.join(', ') || '—'}
            </Col>
            {certificado.codigo && (
              <>
                <Col as="dt" sm={4}>
                  Código público
                </Col>
                <Col as="dd" sm={8}>
                  {certificado.codigo}
                </Col>
                <Col as="dt" sm={4}>
                  Horas complementares
                </Col>
                <Col as="dd" sm={8}>
                  {textoHoras(certificado.horas)}
                </Col>
                <Col as="dt" sm={4}>
                  Data de emissão
                </Col>
                <Col as="dd" sm={8}>
                  {formatarData(certificado.emitidoEm)}
                </Col>
                <Col as="dt" sm={4}>
                  Assinatura
                </Col>
                <Col as="dd" sm={8}>
                  {certificado.assinaturaNome} · {certificado.assinaturaCargo}
                </Col>
                <Col as="dt" sm={4}>
                  Aprovado por
                </Col>
                <Col as="dd" sm={8}>
                  {certificado.aprovadoPor}
                </Col>
              </>
            )}
            {certificado.observacao && (
              <>
                <Col as="dt" sm={4}>
                  Observação
                </Col>
                <Col as="dd" sm={8}>
                  {certificado.observacao}
                </Col>
              </>
            )}
          </Row>
        </Card.Body>
      </Card>

      {autorizacoes.verHistorico && <HistoricoCertificado historico={certificado.historico} />}

      <Link to={CAMINHO_PESQUISA} className="btn btn-outline-secondary">
        Voltar aos certificados
      </Link>
    </div>
  );
}

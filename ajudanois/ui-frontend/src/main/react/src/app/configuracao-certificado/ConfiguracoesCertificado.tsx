import { useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card, Col, Row } from 'react-bootstrap';
import { Link } from 'react-router';
import { clienteConsultas } from '../../d5';
import { PreviaAssinatura } from './PreviaAssinatura';
import {
  CAMINHO_INCLUSAO_ASSINATURA,
  caminhoAssinatura,
  caminhoHoras,
  consultaAssinatura,
  consultaHoras,
  removerImagem,
} from './api';
import { useSalvarConfiguracao } from './useSalvarConfiguracao';

export const loader = () =>
  Promise.all([
    clienteConsultas.ensureQueryData(consultaAssinatura),
    clienteConsultas.ensureQueryData(consultaHoras),
  ]);

/** F08: a assinatura e as horas complementares dos certificados, definidas pela coordenação. */
export function ConfiguracoesCertificado() {
  const { data: assinatura } = useSuspenseQuery(consultaAssinatura);
  const { data: horas } = useSuspenseQuery(consultaHoras);
  const atual = assinatura.agregado;
  const identificador = atual?.identificador ?? '';
  const remover = useSalvarConfiguracao(
    () => removerImagem(identificador),
    'Imagem da assinatura removida.',
  );

  return (
    <div>
      <h1 className="h3 mb-1">Configurações de certificado</h1>
      <p className="text-secondary mb-4">
        A assinatura dos certificados e as horas complementares de cada monitoria.
      </p>
      <Row className="g-4">
        <Col lg={6}>
          <Card className="shadow-sm h-100">
            <Card.Header className="bg-body fw-semibold">Assinatura</Card.Header>
            <Card.Body>
              {atual ? (
                <>
                  <PreviaAssinatura assinatura={atual} />
                  <div className="d-flex flex-wrap gap-2 mt-3">
                    {assinatura.autorizacoes.alterar && (
                      <Link
                        to={caminhoAssinatura(identificador, 'alteracao')}
                        className="btn btn-primary"
                      >
                        Alterar
                      </Link>
                    )}
                    {assinatura.autorizacoes.removerImagem && atual.imagem && (
                      <Button
                        variant="outline-secondary"
                        disabled={remover.isPending}
                        onClick={() => {
                          if (
                            window.confirm(
                              'Tem certeza que quer remover a imagem? O certificado passa a mostrar o nome escrito.',
                            )
                          ) {
                            remover.mutate(undefined);
                          }
                        }}
                      >
                        Remover imagem
                      </Button>
                    )}
                    {assinatura.autorizacoes.excluir && (
                      <Link
                        to={caminhoAssinatura(identificador, 'exclusao')}
                        className="btn btn-outline-danger"
                      >
                        Excluir
                      </Link>
                    )}
                  </div>
                </>
              ) : (
                <>
                  <p className="text-secondary">
                    Nenhuma assinatura cadastrada. Sem ela, nenhum certificado pode ser aprovado nem
                    reemitido.
                  </p>
                  {assinatura.autorizacoes.incluir && (
                    <Link to={CAMINHO_INCLUSAO_ASSINATURA} className="btn btn-primary">
                      Cadastrar assinatura
                    </Link>
                  )}
                </>
              )}
            </Card.Body>
          </Card>
        </Col>
        <Col lg={6}>
          <Card className="shadow-sm h-100">
            <Card.Header className="bg-body fw-semibold">Horas complementares</Card.Header>
            <Card.Body>
              {horas.agregado && (
                <>
                  <p className="fs-5 mb-1">
                    {horas.agregado.horasPorMonitoria} horas por monitoria
                  </p>
                  <p className="text-secondary">
                    Para as primeiras {horas.agregado.monitoriasComHoras} monitorias de cada aluno;
                    as seguintes saem sem horas complementares. Valem as horas do dia em que o aluno
                    se inscreveu no processo seletivo.
                  </p>
                  {horas.autorizacoes.alterar && horas.agregado.identificador && (
                    <Link
                      to={caminhoHoras(horas.agregado.identificador)}
                      className="btn btn-primary"
                    >
                      Alterar
                    </Link>
                  )}
                </>
              )}
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </div>
  );
}

import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card, Spinner } from 'react-bootstrap';
import { Link, useNavigate } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import {
  chaveHistorico,
  confirmarHistorico,
  consultaHistorico,
  descartarHistorico,
  formatarDataHora,
} from './api';
import { TabelaDisciplinas } from './TabelaDisciplinas';
import { CAMINHO_ENVIO, CAMINHO_HISTORICO, Voltar } from './Voltar';

/**
 * Conferência das disciplinas extraídas (RN005): o aluno confirma, e o envio passa a ser o
 * histórico dele (RN006), ou descarta e mantém o histórico anterior.
 */
export function ConferenciaHistorico() {
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const consulta = useQuery(consultaHistorico());
  const pendente = consulta.data?.pendente;

  const concluir = async (mensagem: string) => {
    await clienteConsultas.invalidateQueries({ queryKey: chaveHistorico });
    publicar('sucesso', mensagem, 1);
    navegar(CAMINHO_HISTORICO);
  };

  const confirmar = useMutation({
    mutationFn: confirmarHistorico,
    onSuccess: () => concluir('Histórico confirmado. Ele vale para as inscrições deste semestre.'),
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const descartar = useMutation({
    mutationFn: descartarHistorico,
    onSuccess: () => concluir('Envio descartado.'),
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const ocupado = confirmar.isPending || descartar.isPending;

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Conferir disciplinas</h1>
      <p className="text-secondary mb-4">
        Estas são as disciplinas aprovadas encontradas no PDF. Se estiverem certas, confirme: o
        histórico passa a valer e substitui o anterior. Se algo estiver errado, descarte e envie o
        arquivo certo.
      </p>

      {consulta.isPending && <Spinner animation="border" role="status" />}
      {consulta.isError && <Alert variant="danger">{mensagemErro(consulta.error)}</Alert>}

      {consulta.data && !pendente && (
        <Card className="shadow-sm" style={{ maxWidth: '36rem' }}>
          <Card.Body>
            <p className="mb-3">Não há histórico aguardando conferência.</p>
            <Link to={CAMINHO_ENVIO} className="btn btn-primary">
              Enviar histórico
            </Link>
          </Card.Body>
        </Card>
      )}

      {pendente && (
        <Card className="shadow-sm">
          <Card.Header className="bg-white">
            <span className="fw-semibold">Semestre {pendente.semestre}</span>
            <span className="text-secondary small ms-2">
              enviado em {formatarDataHora(pendente.enviadoEm)} · {pendente.formato}
            </span>
          </Card.Header>
          <Card.Body className="p-0">
            <TabelaDisciplinas disciplinas={pendente.disciplinas} />
          </Card.Body>
          <Card.Footer className="bg-white d-flex flex-wrap gap-2">
            <Button disabled={ocupado} onClick={() => confirmar.mutate()}>
              Confirmar disciplinas
            </Button>
            <Button
              variant="outline-danger"
              disabled={ocupado}
              onClick={() => {
                if (window.confirm('Tem certeza que quer descartar este envio?')) {
                  descartar.mutate();
                }
              }}
            >
              Descartar envio
            </Button>
          </Card.Footer>
        </Card>
      )}
    </div>
  );
}

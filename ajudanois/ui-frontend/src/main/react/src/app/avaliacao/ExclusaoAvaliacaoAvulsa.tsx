import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card } from 'react-bootstrap';
import { Link, useNavigate, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import {
  CAMINHO_MINHAS,
  chaveAvaliacoes,
  consultaAvaliacaoAvulsa,
  excluirAvaliacao,
  formatarDataHora,
} from './api';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaAvaliacaoAvulsa(params['id']!, 'exclusao'));

/** Exclusão da avaliação avulsa pelo próprio aluno (RN010): não pode ser desfeita. */
export function ExclusaoAvaliacaoAvulsa() {
  const { id = '' } = useParams();
  const { data } = useSuspenseQuery(consultaAvaliacaoAvulsa(id, 'exclusao'));
  const avaliacao = data.agregado;
  const navigate = useNavigate();
  const cliente = useQueryClient();
  const { publicar } = useNotificacoes();
  const excluir = useMutation({
    mutationFn: () => excluirAvaliacao(id),
    onSuccess: async () => {
      publicar('sucesso', 'Avaliação excluída.');
      await cliente.invalidateQueries({ queryKey: chaveAvaliacoes });
      navigate(CAMINHO_MINHAS);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <Voltar para={CAMINHO_MINHAS} rotulo="Minhas avaliações anônimas" />
      <h1 className="h3 mb-4">Excluir avaliação</h1>
      <Card className="shadow-sm">
        <Card.Body>
          <blockquote className="border-start border-3 ps-3 mb-3" style={{ whiteSpace: 'pre-wrap' }}>
            {avaliacao.texto}
            <footer className="small text-secondary mt-1">
              Enviada em {formatarDataHora(avaliacao.enviadaEm)}
            </footer>
          </blockquote>
          {!data.autorizacoes.excluir ? (
            <Alert variant="secondary">Esta avaliação já foi excluída.</Alert>
          ) : (
            <>
              <p>
                Tem certeza que quer excluir esta avaliação? Isso não pode ser desfeito. O professor e a
                coordenação passam a ver só “Avaliação excluída pelo aluno”, e a exclusão não libera outra
                avaliação neste mês.
              </p>
              <div className="d-flex gap-2">
                <Button variant="danger" disabled={excluir.isPending} onClick={() => excluir.mutate()}>
                  Excluir avaliação
                </Button>
                <Link to={CAMINHO_MINHAS} className="btn btn-outline-secondary">
                  Cancelar
                </Link>
              </div>
            </>
          )}
        </Card.Body>
      </Card>
    </div>
  );
}

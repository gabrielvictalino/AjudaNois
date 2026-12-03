import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card } from 'react-bootstrap';
import { Link, useNavigate, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import {
  caminhoAtividade,
  caminhoAtividades,
  chaveAtividades,
  consultaAtividade,
  excluirAtividade,
  formatarMomento,
} from './api';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaAtividade(params['id']!));

/** Exclusão da atividade (RN011): só enquanto não tem entregas. */
export function ExclusaoAtividade() {
  const { id = '' } = useParams();
  const { data: atividade } = useSuspenseQuery(consultaAtividade(id));
  const navegar = useNavigate();
  const consultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const excluir = useMutation({
    mutationFn: () => excluirAtividade(id),
    onSuccess: async () => {
      navegar(caminhoAtividades(atividade.sala));
      consultas.removeQueries({ queryKey: [...chaveAtividades, 'visualizacao', id] });
      await consultas.invalidateQueries({ queryKey: chaveAtividades });
      publicar('sucesso', 'Atividade excluída.');
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <Voltar para={caminhoAtividade(id)} rotulo="Atividade" />
      <h1 className="h3 mb-4">Excluir atividade</h1>
      <Card className="shadow-sm">
        <Card.Body>
          <p className="fw-semibold mb-1">{atividade.titulo}</p>
          <p className="text-secondary">Prazo: {formatarMomento(atividade.prazo)}</p>
          {atividade.possuiEntregas ? (
            <Alert variant="secondary" className="mb-0">
              A atividade já tem entregas e não pode ser excluída.
            </Alert>
          ) : !atividade.autorizacoes.excluir ? (
            <Alert variant="secondary" className="mb-0">
              Você não pode excluir esta atividade.
            </Alert>
          ) : (
            <>
              <p>Tem certeza que quer excluir esta atividade? Isso não pode ser desfeito.</p>
              <div className="d-flex gap-2">
                <Button variant="danger" disabled={excluir.isPending} onClick={() => excluir.mutate()}>
                  Excluir atividade
                </Button>
                <Link to={caminhoAtividade(id)} className="btn btn-outline-secondary">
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

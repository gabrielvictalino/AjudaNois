import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Button, Card } from 'react-bootstrap';
import { Link, useNavigate, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas as cliente, mensagemErro, useNotificacoes } from '../../d5';
import {
  caminhoMural,
  caminhoPostagem,
  chavePostagens,
  consultaPostagem,
  excluirPostagem,
} from './api';
import { EtiquetaPostagem } from './EtiquetaPostagem';
import { VoltarMural } from './VoltarMural';

export const loader = ({ params }: LoaderFunctionArgs) =>
  cliente.ensureQueryData(consultaPostagem(params['id']!));

/** Confirmação da exclusão da postagem (RN012). */
export function ExclusaoPostagem() {
  const { id = '' } = useParams();
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const {
    data: { postagem },
  } = useSuspenseQuery(consultaPostagem(id));

  const excluir = useMutation({
    mutationFn: () => excluirPostagem(id),
    onSuccess: async () => {
      publicar('sucesso', `Postagem "${postagem.titulo}" excluída.`, 1);
      navegar(caminhoMural(postagem.sala));
      clienteConsultas.removeQueries({ queryKey: [...chavePostagens, 'visualizacao', id] });
      await clienteConsultas.invalidateQueries({ queryKey: chavePostagens });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <VoltarMural sala={postagem.sala} />
      <h1 className="h3 mb-1">Excluir postagem</h1>
      <p className="text-secondary mb-4">A postagem sai do mural e não pode ser recuperada.</p>
      <Card className="shadow-sm" style={{ maxWidth: '36rem' }}>
        <Card.Body>
          <p>
            Tem certeza que quer excluir <EtiquetaPostagem postagem={postagem} />{' '}
            <strong>{postagem.titulo}</strong>, de {postagem.autorNome}?
          </p>
          <div className="d-flex gap-2">
            <Button variant="danger" disabled={excluir.isPending} onClick={() => excluir.mutate()}>
              Sim, excluir
            </Button>
            <Link to={caminhoPostagem(id, 'visualizacao')} className="btn btn-outline-secondary">
              Cancelar
            </Link>
          </div>
        </Card.Body>
      </Card>
    </div>
  );
}

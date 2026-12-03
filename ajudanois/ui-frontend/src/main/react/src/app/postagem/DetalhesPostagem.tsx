import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Badge, Button, Card } from 'react-bootstrap';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas as cliente, mensagemErro, useNotificacoes } from '../../d5';
import {
  caminhoPostagem,
  chavePostagens,
  consultaPostagem,
  fixarPostagem,
  formatarDataHora,
  marcarComoLido,
} from './api';
import { ComentariosPostagem } from '../conversa/ComentariosPostagem';
import { consultaComentariosPostagem } from '../conversa/api';
import { ConteudoPostagem } from './ConteudoPostagem';
import { EtiquetaPostagem } from './EtiquetaPostagem';
import { VoltarMural } from './VoltarMural';

export const loader = async ({ params }: LoaderFunctionArgs) => {
  const { postagem } = await cliente.ensureQueryData(consultaPostagem(params['id']!));
  return cliente.ensureQueryData(consultaComentariosPostagem(postagem.sala, params['id']!));
};

/** Página da postagem, com as ações de quem pode editar, fixar, excluir ou marcar como lido. */
export function DetalhesPostagem() {
  const { id = '' } = useParams();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const { data } = useSuspenseQuery(consultaPostagem(id));
  const { postagem: p, autorizacoes, destinatarios, leitores } = data;
  const comunicado = p.modelo === 'COMUNICADO';

  const atualizar = () => clienteConsultas.invalidateQueries({ queryKey: chavePostagens });
  const fixar = useMutation({
    mutationFn: (fixado: boolean) => fixarPostagem(id, fixado),
    onSuccess: async (_resultado, fixado) => {
      await atualizar();
      publicar('sucesso', fixado ? 'Comunicado fixado no topo.' : 'Comunicado desafixado.', 1);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
  const ler = useMutation({
    mutationFn: () => marcarComoLido(id),
    onSuccess: async () => {
      await atualizar();
      publicar('sucesso', 'Comunicado marcado como lido.', 1);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <VoltarMural sala={p.sala} />
      <div className="d-flex flex-wrap align-items-center gap-2 mb-2">
        <EtiquetaPostagem postagem={p} />
        {p.fixado && <Badge bg="dark">Fixado no topo</Badge>}
        {p.urgente && <Badge bg="danger">Urgente</Badge>}
      </div>
      <h1 className="h3 mb-1">{p.titulo}</h1>
      <p className="text-secondary mb-3">
        {p.autorNome} · publicada em {formatarDataHora(p.publicadaEm)}
        {p.editadaEm && ` · editada em ${formatarDataHora(p.editadaEm)}`}
      </p>

      <div className="d-flex flex-wrap gap-2 mb-3">
        {autorizacoes.marcarComoLido && (
          <Button disabled={ler.isPending} onClick={() => ler.mutate()}>
            Marcar como lido
          </Button>
        )}
        {comunicado && p.lidoPorMim && (
          <Badge bg="success" className="align-self-center">
            Lido
          </Badge>
        )}
        {autorizacoes.alterar && (
          <Link to={caminhoPostagem(id, 'alteracao')} className="btn btn-outline-primary">
            Editar
          </Link>
        )}
        {autorizacoes.fixar && (
          <Button
            variant="outline-dark"
            disabled={fixar.isPending}
            onClick={() => fixar.mutate(true)}
          >
            Fixar no topo
          </Button>
        )}
        {autorizacoes.desafixar && (
          <Button
            variant="outline-dark"
            disabled={fixar.isPending}
            onClick={() => fixar.mutate(false)}
          >
            Desafixar
          </Button>
        )}
        {autorizacoes.excluir && (
          <Link to={caminhoPostagem(id, 'exclusao')} className="btn btn-outline-danger">
            Excluir
          </Link>
        )}
      </div>

      <Card className="shadow-sm mb-3" style={{ borderLeft: `4px solid ${p.tipoCor}` }}>
        <Card.Body>
          <ConteudoPostagem postagem={p} />
        </Card.Body>
      </Card>

      {comunicado && (
        <Card className="shadow-sm">
          <Card.Body>
            <h2 className="h6">Destinatários</h2>
            <p>
              {destinatarios.length === 0
                ? 'A sala toda.'
                : destinatarios.map((pessoa) => pessoa.nome).join(', ')}
            </p>
            {autorizacoes.verLeituras && (
              <>
                <h2 className="h6">{p.leituras === 1 ? '1 leitura' : `${p.leituras} leituras`}</h2>
                {leitores.length > 0 && (
                  <ul className="mb-0">
                    {leitores.map((pessoa) => (
                      <li key={pessoa.email}>{pessoa.nome}</li>
                    ))}
                  </ul>
                )}
              </>
            )}
          </Card.Body>
        </Card>
      )}
      <ComentariosPostagem sala={p.sala} postagem={id} />
    </div>
  );
}

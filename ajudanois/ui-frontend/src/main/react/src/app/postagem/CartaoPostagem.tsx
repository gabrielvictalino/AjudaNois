import { Badge, Card } from 'react-bootstrap';
import { Link } from 'react-router';
import {
  caminhoAbertura,
  caminhoChamada,
  caminhoPresencaPeloLink,
  type ChamadaNoMural,
} from '../chamada/api';
import { caminhoPostagem, formatarDataHora, type PostagemResumo } from './api';
import { ConteudoPostagem } from './ConteudoPostagem';
import { EtiquetaPostagem } from './EtiquetaPostagem';
import { ComentariosNoCartao, referenciaComentarios } from '../conversa/ComentariosNoCartao';

interface Props {
  postagem: PostagemResumo;
  /** A equipe vê as leituras dos comunicados (RN006). */
  equipe: boolean;
  /** Na aula, a chamada ligada a ela (F11, RN003). */
  chamada?: ChamadaNoMural;
  /** Na aula, a equipe da sala ativa pode abrir a chamada ligada a ela (F11, RN003). */
  abreChamada?: boolean;
}

/** Uma postagem no mural, com o link para a página dela. */
export function CartaoPostagem({ postagem: p, equipe, chamada, abreChamada = false }: Props) {
  const comunicado = p.modelo === 'COMUNICADO';
  return (
    <Card
      className="shadow-sm mb-3"
      style={{ borderLeft: `4px solid ${p.tipoCor}` }}
      data-testid="postagem"
    >
      <Card.Body>
        <div className="d-flex flex-wrap align-items-center gap-2 mb-2">
          <EtiquetaPostagem postagem={p} />
          {p.fixado && <Badge bg="dark">Fixado no topo</Badge>}
          {p.urgente && <Badge bg="danger">Urgente</Badge>}
          {comunicado && !equipe && (
            <Badge
              bg={p.lidoPorMim ? 'success' : 'warning'}
              text={p.lidoPorMim ? undefined : 'dark'}
            >
              {p.lidoPorMim ? 'Lido' : 'Não lido'}
            </Badge>
          )}
        </div>
        <Card.Title as="h2" className="h5">
          <Link
            to={caminhoPostagem(p.identificador, 'visualizacao')}
            className="text-decoration-none"
          >
            {p.titulo}
          </Link>
        </Card.Title>
        <p className="small text-secondary mb-2">
          {p.autorNome} · {formatarDataHora(p.publicadaEm)}
          {p.editadaEm && ` · editada em ${formatarDataHora(p.editadaEm)}`}
          {comunicado &&
            ` · para ${p.destinatarios === 0 ? 'a sala toda' : `${p.destinatarios} aluno(s)`}`}
          {comunicado && equipe && ` · ${p.leituras} leitura(s)`}
        </p>
        <ConteudoPostagem postagem={p} />
        {p.modelo === 'AULA' && (
          <div className="mt-2">
            {!equipe && chamada?.codigo && (
              <Link to={caminhoPresencaPeloLink(chamada.codigo)} className="btn btn-primary btn-sm">
                Marcar presença
              </Link>
            )}
            {!equipe && chamada?.presente && (
              <span className="small text-success">✓ Presença marcada</span>
            )}
            {equipe && chamada && (
              <Link
                to={caminhoChamada(chamada.identificador)}
                className="btn btn-outline-primary btn-sm"
              >
                Ver a chamada desta aula
              </Link>
            )}
            {equipe && !chamada && abreChamada && (
              <Link
                to={caminhoAbertura(p.sala, p.identificador)}
                className="btn btn-outline-primary btn-sm"
              >
                Abrir chamada desta aula
              </Link>
            )}
          </div>
        )}
      </Card.Body>
      <ComentariosNoCartao
        sala={p.sala}
        postagem={referenciaComentarios.postagem(p.identificador)}
      />
    </Card>
  );
}

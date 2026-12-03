import { Badge, Card } from 'react-bootstrap';
import { Link } from 'react-router';
import { caminhoPostagem, formatarDataHora, type PostagemResumo } from './api';
import { ConteudoPostagem } from './ConteudoPostagem';
import { EtiquetaPostagem } from './EtiquetaPostagem';

interface Props {
  postagem: PostagemResumo;
  /** A equipe vê as leituras dos comunicados (RN006). */
  equipe: boolean;
}

/** Uma postagem no mural, com o link para a página dela. */
export function CartaoPostagem({ postagem: p, equipe }: Props) {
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
            <Badge bg={p.lidoPorMim ? 'success' : 'warning'} text={p.lidoPorMim ? undefined : 'dark'}>
              {p.lidoPorMim ? 'Lido' : 'Não lido'}
            </Badge>
          )}
        </div>
        <Card.Title as="h2" className="h5">
          <Link to={caminhoPostagem(p.identificador, 'visualizacao')} className="text-decoration-none">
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
      </Card.Body>
    </Card>
  );
}

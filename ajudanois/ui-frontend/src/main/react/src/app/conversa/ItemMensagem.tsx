import { Badge, Button } from 'react-bootstrap';
import { Link } from 'react-router';
import {
  caminhoAnexo,
  caminhoEdicao,
  formatarMomento,
  formatarTamanho,
  type Mensagem,
  type TipoConversa,
} from './api';
import { Avatar } from './Avatar';

interface Props {
  mensagem: Mensagem;
  tipo: TipoConversa;
  primeiraNaoLida: boolean;
  aoResponder: (mensagem: Mensagem) => void;
  aoExcluir: (mensagem: Mensagem) => void;
  aoOcultar: (mensagem: Mensagem) => void;
}

const TEXTO_REMOVIDO = {
  APAGADA: 'Mensagem apagada',
  OCULTADA: 'Mensagem ocultada pela moderação',
} as const;

/** RN009: na individual, "Lida"; no chat e nos comentários, quantos leram e quem são. */
function Leituras({ mensagem, tipo }: { mensagem: Mensagem; tipo: TipoConversa }) {
  if (!mensagem.minha || mensagem.situacao !== 'VISIVEL') return null;
  if (tipo === 'INDIVIDUAL') {
    return <span className="ms-2">{mensagem.leituras.length > 0 ? '✓✓ Lida' : '✓ Enviada'}</span>;
  }
  if (mensagem.leituras.length === 0) return <span className="ms-2">Ninguém leu ainda</span>;
  return (
    <span className="ms-2" title={mensagem.leituras.map((l) => `${l.leitor.nome} às ${formatarMomento(l.lidaEm)}`).join('\n')}>
      Lida por {mensagem.leituras.length}: {mensagem.leituras.map((l) => l.leitor.nome).join(', ')}
    </span>
  );
}

/** Uma mensagem da conversa, com a resposta, o anexo, as leituras e as ações permitidas. */
export function ItemMensagem({ mensagem, tipo, primeiraNaoLida, aoResponder, aoExcluir, aoOcultar }: Props) {
  const removida = mensagem.situacao !== 'VISIVEL';
  return (
    <>
      {primeiraNaoLida && (
        <div className="d-flex align-items-center gap-2 my-2 text-primary small" id="primeira-nao-lida">
          <hr className="flex-grow-1 my-0" /> Mensagens novas <hr className="flex-grow-1 my-0" />
        </div>
      )}
      <article
        id={`mensagem-${mensagem.identificador}`}
        className={`d-flex gap-2 mb-3 ${mensagem.minha ? 'flex-row-reverse text-end' : ''}`}
      >
        <Avatar nome={mensagem.autor.nome} tamanho={36} />
        <div
          className={`rounded-3 px-3 py-2 ${mensagem.minha ? 'bg-primary-subtle' : 'bg-body-tertiary'}`}
          style={{ maxWidth: '75%' }}
        >
          <div className="small text-secondary mb-1">
            <strong className="text-body">{mensagem.minha ? 'Você' : mensagem.autor.nome}</strong>
            {' · '}
            {formatarMomento(mensagem.enviadaEm)}
            {mensagem.editadaEm && !removida && (
              <Badge bg="light" text="dark" className="ms-2" title={`Editada em ${formatarMomento(mensagem.editadaEm)}`}>
                editada
              </Badge>
            )}
          </div>
          {mensagem.resposta && (
            <a
              href={`#mensagem-${mensagem.resposta.identificador}`}
              className="d-block border-start border-3 ps-2 mb-2 small text-decoration-none text-secondary text-start"
            >
              <strong>{mensagem.resposta.autor.nome}:</strong>{' '}
              {mensagem.resposta.situacao === 'VISIVEL'
                ? mensagem.resposta.trecho
                : TEXTO_REMOVIDO[mensagem.resposta.situacao]}
            </a>
          )}
          {removida ? (
            <p className="fst-italic text-secondary mb-0">{TEXTO_REMOVIDO[mensagem.situacao as 'APAGADA' | 'OCULTADA']}</p>
          ) : (
            <>
              {mensagem.texto && (
                <p className="mb-0 text-start" style={{ whiteSpace: 'pre-wrap', overflowWrap: 'anywhere' }}>
                  {mensagem.texto}
                </p>
              )}
              {mensagem.anexo && (
                <div className="mt-2 text-start">
                  {mensagem.anexo.tipoConteudo.startsWith('image/') && (
                    <img
                      src={caminhoAnexo(mensagem.identificador)}
                      alt={`Prévia de ${mensagem.anexo.nome}`}
                      className="img-fluid rounded mb-1 d-block"
                      style={{ maxHeight: 200 }}
                    />
                  )}
                  <a href={caminhoAnexo(mensagem.identificador)} target="_blank" rel="noreferrer">
                    📎 {mensagem.anexo.nome}
                  </a>{' '}
                  <small className="text-secondary">
                    ({formatarTamanho(mensagem.anexo.tamanhoEmBytes)}
                    {mensagem.anexo.temPrevia ? ', abre a prévia' : ''})
                  </small>
                </div>
              )}
            </>
          )}
          <div className="small text-secondary mt-1">
            <Leituras mensagem={mensagem} tipo={tipo} />
          </div>
          {(mensagem.podeResponder || mensagem.podeEditar || mensagem.podeExcluir || mensagem.podeOcultar) && (
            <div className={`d-flex flex-wrap gap-1 mt-1 ${mensagem.minha ? 'justify-content-end' : ''}`}>
              {mensagem.podeResponder && (
                <Button size="sm" variant="link" className="p-0 me-2" onClick={() => aoResponder(mensagem)}>
                  Responder
                </Button>
              )}
              {mensagem.podeEditar && (
                <Link to={caminhoEdicao(mensagem.identificador)} className="btn btn-link btn-sm p-0 me-2">
                  Editar
                </Link>
              )}
              {mensagem.podeExcluir && (
                <Button size="sm" variant="link" className="p-0 me-2 text-danger" onClick={() => aoExcluir(mensagem)}>
                  Excluir
                </Button>
              )}
              {mensagem.podeOcultar && (
                <Button size="sm" variant="link" className="p-0 text-warning-emphasis" onClick={() => aoOcultar(mensagem)}>
                  Ocultar
                </Button>
              )}
            </div>
          )}
        </div>
      </article>
    </>
  );
}

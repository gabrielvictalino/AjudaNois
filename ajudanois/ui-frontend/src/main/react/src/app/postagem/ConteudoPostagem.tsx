import { formatarDataHora, formatarTamanho, urlAnexo, type PostagemResumo } from './api';

interface Props {
  postagem: PostagemResumo;
}

/** O que cada tipo mostra no mural (campos por tipo da F06). */
export function ConteudoPostagem({ postagem: p }: Props) {
  return (
    <>
      {p.modelo === 'AULA' && (
        <p className="mb-2">
          <strong>Data:</strong> {formatarDataHora(p.aulaData)}
          {p.aulaHorario && <>, às {p.aulaHorario.slice(0, 5)}</>}
        </p>
      )}
      {p.modelo === 'MATERIAL_DIDATICO' && p.unidade && (
        <p className="mb-2">
          <strong>Unidade ou assunto:</strong> {p.unidade}
        </p>
      )}
      {p.texto && (
        <p className="mb-2" style={{ whiteSpace: 'pre-line' }}>
          {p.texto}
        </p>
      )}
      <div className="d-flex flex-wrap gap-2">
        {p.aulaLink && (
          <a href={p.aulaLink} target="_blank" rel="noreferrer" className="btn btn-sm btn-primary">
            Entrar na aula
          </a>
        )}
        {p.link && (
          <a href={p.link} target="_blank" rel="noreferrer" className="btn btn-sm btn-outline-primary">
            Abrir link
          </a>
        )}
        {p.anexoNome && (
          <a href={urlAnexo(p.identificador)} className="btn btn-sm btn-outline-secondary" download>
            Baixar {p.anexoNome} ({formatarTamanho(p.anexoTamanho)})
          </a>
        )}
      </div>
    </>
  );
}

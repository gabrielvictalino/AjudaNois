import type { PostagemResumo } from './api';

interface Props {
  postagem: PostagemResumo;
}

/** Etiqueta com o nome e a cor do tipo; o tipo excluído mantém os últimos (F01, RN006). */
export function EtiquetaPostagem({ postagem }: Props) {
  return (
    <span
      className="badge fw-normal"
      style={{ backgroundColor: postagem.tipoCor, color: postagem.tipoCorTexto }}
      data-testid="etiqueta-postagem"
    >
      {postagem.tipoNome}
      {postagem.tipoExcluido && ' (tipo excluído)'}
    </span>
  );
}

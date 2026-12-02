import { corDoTexto } from './api';

interface Props {
  nome: string;
  cor: string;
}

/** Etiqueta do tipo de postagem, com o texto preto ou branco conforme o contraste (RN004). */
export function Etiqueta({ nome, cor }: Props) {
  return (
    <span
      className="badge fs-6 fw-normal"
      style={{ backgroundColor: cor, color: corDoTexto(cor) }}
      data-testid="etiqueta"
    >
      {nome || 'Sem nome'}
    </span>
  );
}

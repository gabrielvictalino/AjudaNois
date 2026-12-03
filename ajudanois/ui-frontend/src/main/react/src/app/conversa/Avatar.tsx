import { iniciais } from './api';

interface Props {
  nome: string;
  tamanho?: number;
}

/** Círculo com as iniciais da pessoa. */
export function Avatar({ nome, tamanho = 40 }: Props) {
  return (
    <span
      aria-hidden="true"
      className="rounded-circle bg-primary-subtle text-primary-emphasis fw-semibold d-inline-flex align-items-center justify-content-center flex-shrink-0"
      style={{ width: tamanho, height: tamanho, fontSize: tamanho * 0.38 }}
    >
      {iniciais(nome)}
    </span>
  );
}

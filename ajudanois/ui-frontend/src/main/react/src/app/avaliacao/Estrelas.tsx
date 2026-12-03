interface Props {
  quantidade: number;
}

/** Nota de 1 a 5 em estrelas, com o número para leitores de tela. */
export function Estrelas({ quantidade }: Props) {
  return (
    <span className="text-warning text-nowrap" aria-label={`${quantidade} de 5 estrelas`} title={`${quantidade} de 5`}>
      {'★'.repeat(quantidade)}
      <span className="text-secondary opacity-50">{'★'.repeat(5 - quantidade)}</span>
    </span>
  );
}

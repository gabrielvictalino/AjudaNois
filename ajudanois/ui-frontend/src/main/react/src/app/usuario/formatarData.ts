/** Data e hora curtas, em pt-BR. */
export function formatarData(data: string): string {
  return new Date(data).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

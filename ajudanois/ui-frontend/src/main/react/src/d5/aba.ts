/**
 * Código desta aba do navegador. O cookie da sessão vale para todas as abas; com o código, o
 * backend sabe qual dos logins da sessão é o desta aba.
 */
const CHAVE = 'ajudanois.aba';

export function gerarAba(): string {
  // `crypto.randomUUID` não existe fora de HTTPS e de localhost.
  return Array.from(crypto.getRandomValues(new Uint8Array(16)), (byte) =>
    byte.toString(16).padStart(2, '0'),
  ).join('');
}

let nova = sessionStorage.getItem(CHAVE) === null;
let aba = sessionStorage.getItem(CHAVE) ?? gerarAba();

/** A aba recém-aberta pede ao backend para começar com o último login feito no navegador. */
export function cabecalhosAba(): Record<string, string> {
  return nova ? { 'X-Aba': aba, 'X-Aba-Nova': 'true' } : { 'X-Aba': aba };
}

/** Passa a usar o código informado ou, sem ele, confirma o atual: a aba deixa de ser nova. */
export function fixarAba(codigo: string = aba): void {
  aba = codigo;
  nova = false;
  sessionStorage.setItem(CHAVE, aba);
}

/** Endereço de arquivo do backend aberto direto pelo navegador, que não envia cabeçalhos. */
export function comAba(caminho: string): string {
  return `${caminho}${caminho.includes('?') ? '&' : '?'}aba=${aba}`;
}

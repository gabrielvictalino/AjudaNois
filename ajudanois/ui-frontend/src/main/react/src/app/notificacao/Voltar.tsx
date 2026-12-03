import { Link } from 'react-router';

export const CAMINHO_CAIXA_SAIDA = '/comunicacao/notificacoes/caixa-de-saida';

export function Voltar() {
  return (
    <Link to={CAMINHO_CAIXA_SAIDA} className="btn btn-link px-0 mb-3">
      ← Caixa de saída de e-mails
    </Link>
  );
}

import { Link } from 'react-router';

export const CAMINHO_TIPOS = '/sala/tipo-postagem/pesquisa';

export function Voltar() {
  return (
    <Link to={CAMINHO_TIPOS} className="btn btn-link px-0 mb-3">
      ← Tipos de postagem
    </Link>
  );
}

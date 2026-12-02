import { Link } from 'react-router';

export const CAMINHO_TIPOS = '/sala/tipo-postagem/pesquisa';

export function Voltar() {
  return (
    <Link to={CAMINHO_TIPOS} className="btn btn-outline-secondary mt-4">
      Voltar para Tipos de postagem
    </Link>
  );
}

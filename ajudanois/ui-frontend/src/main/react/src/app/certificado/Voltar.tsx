import { Link } from 'react-router';
import { CAMINHO_PESQUISA } from './api';

/** Volta para a página dos certificados. */
export function Voltar() {
  return (
    <Link to={CAMINHO_PESQUISA} className="btn btn-link px-0 mb-3">
      ← Certificados
    </Link>
  );
}

import { Link } from 'react-router';
import { CAMINHO_CONFIGURACOES } from './api';

/** Volta para a página das configurações de certificado. */
export function Voltar() {
  return (
    <Link to={CAMINHO_CONFIGURACOES} className="btn btn-link px-0 mb-3">
      ← Configurações de certificado
    </Link>
  );
}

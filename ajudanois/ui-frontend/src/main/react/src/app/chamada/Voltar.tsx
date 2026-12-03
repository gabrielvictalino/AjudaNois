import { Link } from 'react-router';
import { caminhoPresencaSala } from './api';

/** Caminho de volta das páginas da F11 para a aba "Presença" da sala. */
export function Voltar({ sala }: { sala: string }) {
  return (
    <Link to={caminhoPresencaSala(sala)} className="btn btn-link px-0 mb-3">
      ← Presença da sala
    </Link>
  );
}

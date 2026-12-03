import { Link } from 'react-router';
import { caminhoMural } from './api';

export function VoltarMural({ sala }: { sala: string }) {
  return (
    <Link to={caminhoMural(sala)} className="btn btn-link px-0 mb-3">
      ← Mural da sala
    </Link>
  );
}

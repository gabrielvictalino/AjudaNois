import { Link } from 'react-router';
import { CAMINHO_MATERIAS } from './api';

export function Voltar() {
  return (
    <Link to={CAMINHO_MATERIAS} className="btn btn-link px-0 mb-3">
      ← Matérias
    </Link>
  );
}

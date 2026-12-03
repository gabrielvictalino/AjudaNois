import { Link } from 'react-router';
import { CAMINHO_PROCESSOS_ABERTOS } from './api';

export function Voltar({
  para = CAMINHO_PROCESSOS_ABERTOS,
  rotulo = 'Processos abertos',
}: {
  para?: string;
  rotulo?: string;
}) {
  return (
    <Link to={para} className="btn btn-link px-0 mb-3">
      ← {rotulo}
    </Link>
  );
}

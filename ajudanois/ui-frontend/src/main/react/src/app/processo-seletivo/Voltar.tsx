import { Link } from 'react-router';
import { CAMINHO_PROCESSOS } from './api';

export function Voltar({
  para = CAMINHO_PROCESSOS,
  rotulo = 'Processos seletivos',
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

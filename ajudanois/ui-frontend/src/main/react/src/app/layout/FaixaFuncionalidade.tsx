import { Badge } from 'react-bootstrap';
import { useLocation } from 'react-router';
import { funcionalidadeDoCaminho } from '../navegacao';

/** Mostra no topo de cada tela a funcionalidade a que ela pertence (F01 a F13). */
export function FaixaFuncionalidade() {
  const { pathname } = useLocation();
  const funcionalidade = funcionalidadeDoCaminho(pathname);
  if (!funcionalidade) {
    return null;
  }
  return (
    <p className="faixa-funcionalidade small text-secondary mb-3">
      <Badge bg="primary" className="me-2">
        {funcionalidade.codigo}
      </Badge>
      {funcionalidade.nome}
    </p>
  );
}

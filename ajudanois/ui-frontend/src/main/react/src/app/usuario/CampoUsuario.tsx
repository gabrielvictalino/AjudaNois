import type { ReactNode } from 'react';
import { Col } from 'react-bootstrap';

/** Um dado do usuário, com o rótulo acima. */
export function CampoUsuario({ rotulo, children }: { rotulo: string; children: ReactNode }) {
  return (
    <Col sm={6} className="mb-3">
      <div className="small text-secondary">{rotulo}</div>
      <div>{children}</div>
    </Col>
  );
}

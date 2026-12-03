import { useSuspenseQuery } from '@tanstack/react-query';
import { Card, Col, Row } from 'react-bootstrap';
import { consultaResumo } from './api';

/** RN013: quantas monitorias com horas o monitor já usou e o total de horas obtidas. */
export function ResumoMonitor() {
  const { data: resumo } = useSuspenseQuery(consultaResumo);
  return (
    <Row className="g-3 mb-4">
      <Col sm={6}>
        <Card className="shadow-sm h-100">
          <Card.Body>
            <div className="text-secondary small">Monitorias com horas</div>
            <div className="fs-4 fw-semibold">
              {resumo.monitoriasComHorasUsadas} de {resumo.limiteMonitorias}
            </div>
          </Card.Body>
        </Card>
      </Col>
      <Col sm={6}>
        <Card className="shadow-sm h-100">
          <Card.Body>
            <div className="text-secondary small">Horas complementares obtidas</div>
            <div className="fs-4 fw-semibold">{resumo.totalHoras} horas</div>
          </Card.Body>
        </Card>
      </Col>
    </Row>
  );
}

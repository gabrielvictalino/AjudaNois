import { useSuspenseQuery } from '@tanstack/react-query';
import { Badge, Card } from 'react-bootstrap';
import { consultaMateriasParaSala } from './api';

/** F10 (RN008): exibe para o professor as matérias ativas que ele leciona. */
export function MateriasLecionadas() {
  const { data: materias } = useSuspenseQuery(consultaMateriasParaSala);
  if (materias.length === 0) {
    return null;
  }

  return (
    <Card className="shadow-sm mb-4">
      <Card.Header className="bg-white fw-semibold">Matérias que você leciona</Card.Header>
      <Card.Body className="d-flex flex-wrap gap-2">
        {materias.map((materia) => (
          <Badge key={materia.identificador} bg="primary" className="fw-normal">
            {materia.codigo} · {materia.nome}
          </Badge>
        ))}
      </Card.Body>
    </Card>
  );
}

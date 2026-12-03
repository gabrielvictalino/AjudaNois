import { useSuspenseQuery } from '@tanstack/react-query';
import { Form } from 'react-bootstrap';
import { consultaSalas } from '../sala/api';

interface Props {
  valor: string;
  aoEscolher: (sala: string) => void;
}

/** Filtro por sala da coordenação e do professor (RN002), com as salas que cada um vê (F04). */
export function FiltroSala({ valor, aoEscolher }: Props) {
  const { data: salas } = useSuspenseQuery(consultaSalas());
  return (
    <Form.Select
      size="sm"
      aria-label="Filtrar pela sala"
      value={valor}
      onChange={(evento) => aoEscolher(evento.target.value)}
      style={{ maxWidth: '16rem' }}
    >
      <option value="">Todas as salas</option>
      {salas.map((sala) => (
        <option key={sala.identificador} value={sala.identificador}>
          {sala.nome}
        </option>
      ))}
    </Form.Select>
  );
}

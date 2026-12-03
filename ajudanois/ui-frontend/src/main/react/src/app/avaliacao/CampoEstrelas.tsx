import { Form } from 'react-bootstrap';

interface Props {
  nome: string;
  valor: number;
  aoMudar: (estrelas: number) => void;
  invalido?: boolean;
}

/** Escolha da nota de 1 a 5 estrelas (RN006). */
export function CampoEstrelas({ nome, valor, aoMudar, invalido = false }: Props) {
  return (
    <div role="radiogroup" aria-label="Nota em estrelas" className="d-flex gap-3 flex-wrap">
      {[1, 2, 3, 4, 5].map((estrelas) => (
        <Form.Check
          key={estrelas}
          type="radio"
          id={`${nome}-${estrelas}`}
          name={nome}
          label={`${'★'.repeat(estrelas)} ${estrelas}`}
          checked={valor === estrelas}
          isInvalid={invalido}
          onChange={() => aoMudar(estrelas)}
        />
      ))}
    </div>
  );
}

import { Button, Spinner } from 'react-bootstrap';
import type { Pessoa } from './api';
import { Avatar } from './Avatar';

interface Props {
  titulo: string;
  pessoas: Pessoa[];
  abrindo: string | null;
  aoEscolher: (pessoa: Pessoa) => void;
}

/** Um grupo de avatares (professores, monitores ou alunos) de uma sala (RN001). */
export function GrupoPessoas({ titulo, pessoas, abrindo, aoEscolher }: Props) {
  if (pessoas.length === 0) return null;
  return (
    <div className="mb-3">
      <h3 className="h6 text-secondary mb-2">{titulo}</h3>
      <div className="d-flex flex-wrap gap-2">
        {pessoas.map((pessoa) => (
          <Button
            key={pessoa.email}
            variant="outline-secondary"
            className="d-flex align-items-center gap-2 text-start"
            disabled={abrindo !== null}
            onClick={() => aoEscolher(pessoa)}
            title={`Conversar com ${pessoa.nome}`}
          >
            {abrindo === pessoa.email ? (
              <Spinner size="sm" animation="border" />
            ) : (
              <Avatar nome={pessoa.nome} tamanho={32} />
            )}
            <span>{pessoa.nome}</span>
          </Button>
        ))}
      </div>
    </div>
  );
}

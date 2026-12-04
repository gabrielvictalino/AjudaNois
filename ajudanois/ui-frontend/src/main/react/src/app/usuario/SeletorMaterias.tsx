import { useQuery } from '@tanstack/react-query';
import { Badge, CloseButton, Dropdown } from 'react-bootstrap';
import { consultaMaterias } from '../materia/api';

interface Props {
  id: string;
  /** Códigos das matérias escolhidas. */
  valor: string[];
  aoMudar: (codigos: string[]) => void;
}

/**
 * Escolha das matérias do professor (F09, RN002 e RN011) entre as matérias ativas cadastradas
 * (F10): clicar numa matéria da lista a adiciona, e clicar de novo numa já adicionada a retira. A
 * lista fica aberta para escolher várias seguidas.
 */
export function SeletorMaterias({ id, valor, aoMudar }: Props) {
  const { data: materias = [], isPending } = useQuery(consultaMaterias({ arquivada: false }));
  const nomes = new Map(materias.map((materia) => [materia.codigo, materia.nome]));
  const alternar = (codigo: string) =>
    aoMudar(valor.includes(codigo) ? valor.filter((c) => c !== codigo) : [...valor, codigo]);

  return (
    <div>
      <Dropdown autoClose="outside">
        <Dropdown.Toggle id={id} variant="outline-secondary" className="w-100 text-start">
          {valor.length === 0
            ? 'Escolher matérias'
            : valor.length === 1
              ? '1 matéria escolhida'
              : `${valor.length} matérias escolhidas`}
        </Dropdown.Toggle>
        <Dropdown.Menu className="w-100" style={{ maxHeight: '18rem', overflowY: 'auto' }}>
          {isPending && <Dropdown.ItemText>Carregando matérias...</Dropdown.ItemText>}
          {!isPending && materias.length === 0 && (
            <Dropdown.ItemText>Nenhuma matéria ativa cadastrada.</Dropdown.ItemText>
          )}
          {materias.map((materia) => {
            const escolhida = valor.includes(materia.codigo);
            return (
              <Dropdown.Item
                key={materia.codigo}
                as="button"
                type="button"
                active={escolhida}
                aria-pressed={escolhida}
                onClick={() => alternar(materia.codigo)}
              >
                <span className="d-inline-block" style={{ width: '1.25rem' }}>
                  {escolhida ? '✓' : ''}
                </span>
                {materia.codigo} · {materia.nome}
              </Dropdown.Item>
            );
          })}
        </Dropdown.Menu>
      </Dropdown>
      {valor.length > 0 && (
        <div className="d-flex flex-wrap gap-2 mt-2">
          {valor.map((codigo) => (
            <Badge
              key={codigo}
              bg="light"
              text="dark"
              className="border d-inline-flex align-items-center gap-1 fw-normal"
            >
              {codigo}
              {nomes.has(codigo) && ` · ${nomes.get(codigo)}`}
              <CloseButton
                aria-label={`Retirar ${codigo}`}
                style={{ fontSize: '0.6rem' }}
                onClick={() => alternar(codigo)}
              />
            </Badge>
          ))}
        </div>
      )}
    </div>
  );
}

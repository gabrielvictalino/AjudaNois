import { Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link } from 'react-router';
import type { SalaDoMonitor } from './api';

export interface CamposRelatorio {
  sala: string;
  titulo: string;
  inicio: string;
  fim: string;
  texto: string;
}

interface Props {
  inicial: CamposRelatorio;
  /** Salas que podem ser escolhidas; na edição, a sala não muda (RN001) e vem só o nome dela. */
  salas?: SalaDoMonitor[];
  nomeSala?: string;
  salvando: boolean;
  cancelar: string;
  aoSalvar: (campos: CamposRelatorio) => void;
}

const TITULO_MAXIMO = 100;
const TEXTO_MAXIMO = 5000;

function hoje(): string {
  const agora = new Date();
  const local = new Date(agora.getTime() - agora.getTimezoneOffset() * 60000);
  return local.toISOString().slice(0, 10);
}

/** Formulário do relatório, usado ao escrever e ao editar o rascunho (RN003 e RN004). */
export function FormularioRelatorio({ inicial, salas, nomeSala, salvando, cancelar, aoSalvar }: Props) {
  const { register, handleSubmit, watch, formState } = useForm<CamposRelatorio>({ values: inicial });
  const erros = formState.errors;
  const texto = watch('texto') ?? '';
  const limite = hoje();

  return (
    <Card className="shadow-sm">
      <Card.Body>
        <Form noValidate onSubmit={handleSubmit(aoSalvar)}>
          {salas ? (
            <Form.Group className="mb-3" controlId="sala">
              <Form.Label>Sala</Form.Label>
              <Form.Select isInvalid={!!erros.sala} {...register('sala', { required: 'Escolha a sala' })}>
                <option value="">Escolha a sala</option>
                {salas.map((sala) => (
                  <option key={sala.identificador} value={sala.identificador}>
                    {sala.nome}
                  </option>
                ))}
              </Form.Select>
              <Form.Text>A sala não pode ser trocada depois.</Form.Text>
              <Form.Control.Feedback type="invalid">{erros.sala?.message}</Form.Control.Feedback>
            </Form.Group>
          ) : (
            <p className="mb-3">
              <strong>Sala:</strong> {nomeSala}
            </p>
          )}

          <Form.Group className="mb-3" controlId="titulo">
            <Form.Label>Título</Form.Label>
            <Form.Control
              placeholder="Relatório de outubro"
              isInvalid={!!erros.titulo}
              {...register('titulo', {
                validate: (valor) => valor.trim() !== '' || 'Informe o título',
                maxLength: { value: TITULO_MAXIMO, message: `Use no máximo ${TITULO_MAXIMO} caracteres` },
              })}
            />
            <Form.Control.Feedback type="invalid">{erros.titulo?.message}</Form.Control.Feedback>
          </Form.Group>

          <fieldset className="mb-3">
            <legend className="form-label fs-6 mb-2">Período coberto</legend>
            <div className="d-flex flex-wrap gap-3">
              <Form.Group controlId="inicio">
                <Form.Label className="small text-secondary">Início</Form.Label>
                <Form.Control
                  type="date"
                  max={limite}
                  isInvalid={!!erros.inicio}
                  {...register('inicio', {
                    required: 'Informe o início',
                    validate: (valor, campos) =>
                      !campos.fim || valor <= campos.fim || 'O início não pode ser depois do fim',
                  })}
                />
                <Form.Control.Feedback type="invalid">{erros.inicio?.message}</Form.Control.Feedback>
              </Form.Group>
              <Form.Group controlId="fim">
                <Form.Label className="small text-secondary">Fim</Form.Label>
                <Form.Control
                  type="date"
                  max={limite}
                  isInvalid={!!erros.fim}
                  {...register('fim', {
                    required: 'Informe o fim',
                    validate: (valor) => valor <= limite || 'O fim não pode estar no futuro',
                  })}
                />
                <Form.Control.Feedback type="invalid">{erros.fim?.message}</Form.Control.Feedback>
              </Form.Group>
            </div>
          </fieldset>

          <Form.Group className="mb-4" controlId="texto">
            <Form.Label>Texto</Form.Label>
            <Form.Control
              as="textarea"
              rows={10}
              placeholder="O que foi trabalhado, as dificuldades da turma, a participação dos alunos e sugestões."
              isInvalid={!!erros.texto}
              {...register('texto', {
                validate: (valor) => valor.trim() !== '' || 'Escreva o texto do relatório',
                maxLength: { value: TEXTO_MAXIMO, message: `Use no máximo ${TEXTO_MAXIMO} caracteres` },
              })}
            />
            <Form.Text>
              {texto.length} de {TEXTO_MAXIMO} caracteres.
            </Form.Text>
            <Form.Control.Feedback type="invalid">{erros.texto?.message}</Form.Control.Feedback>
          </Form.Group>

          <div className="d-flex gap-2">
            <Button type="submit" disabled={salvando}>
              Salvar rascunho
            </Button>
            <Link to={cancelar} className="btn btn-outline-secondary">
              Cancelar
            </Link>
          </div>
        </Form>
      </Card.Body>
    </Card>
  );
}

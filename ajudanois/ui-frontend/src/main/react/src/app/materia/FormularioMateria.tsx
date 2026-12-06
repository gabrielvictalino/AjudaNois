import { Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link } from 'react-router';
import { CAMINHO_MATERIAS, type Materia } from './api';

interface Campos {
  codigo: string;
  nome: string;
  descricao: string;
  professores: string;
}

interface Props {
  inicial?: Materia;
  salvando: boolean;
  aoSalvar: (materia: Materia) => void;
}

/** Formulário da matéria, usado no cadastro e na edição. */
export function FormularioMateria({ inicial, salvando, aoSalvar }: Props) {
  const { register, handleSubmit, formState } = useForm<Campos>({
    values: {
      codigo: inicial?.codigo ?? '',
      nome: inicial?.nome ?? '',
      descricao: inicial?.descricao ?? '',
      professores: (inicial?.professores ?? []).join('\n'),
    },
  });
  const erros = formState.errors;

  const enviar = handleSubmit((campos) =>
    aoSalvar({
      identificador: inicial?.identificador,
      arquivada: inicial?.arquivada,
      codigo: campos.codigo.trim(),
      nome: campos.nome.trim(),
      descricao: campos.descricao.trim() || null,
      professores: campos.professores.split(/[\s,;]+/).filter(Boolean),
    }),
  );

  return (
    <Card className="shadow-sm">
      <Card.Body>
        <Form noValidate onSubmit={enviar}>
          <Form.Group className="mb-3" controlId="codigo">
            <Form.Label>Código</Form.Label>
            <Form.Control
              isInvalid={!!erros.codigo}
              {...register('codigo', {
                required: 'Informe o código',
                pattern: { value: /^\d{1,10}$/, message: 'Use só números, com até 10 dígitos' },
              })}
            />
            <Form.Control.Feedback type="invalid">{erros.codigo?.message}</Form.Control.Feedback>
          </Form.Group>
          <Form.Group className="mb-3" controlId="nome">
            <Form.Label>Nome</Form.Label>
            <Form.Control
              isInvalid={!!erros.nome}
              {...register('nome', {
                required: 'Informe o nome',
                maxLength: { value: 120, message: 'Use no máximo 120 caracteres' },
              })}
            />
            <Form.Control.Feedback type="invalid">{erros.nome?.message}</Form.Control.Feedback>
          </Form.Group>
          <Form.Group className="mb-3" controlId="descricao">
            <Form.Label>Descrição (opcional)</Form.Label>
            <Form.Control
              as="textarea"
              rows={3}
              isInvalid={!!erros.descricao}
              {...register('descricao', { maxLength: { value: 500, message: 'Use no máximo 500 caracteres' } })}
            />
            <Form.Control.Feedback type="invalid">{erros.descricao?.message}</Form.Control.Feedback>
          </Form.Group>
          <Form.Group className="mb-4" controlId="professores">
            <Form.Label>Professores</Form.Label>
            <Form.Control
              as="textarea"
              rows={3}
              placeholder="Um e-mail por linha"
              disabled={Boolean(inicial?.arquivada)}
              isInvalid={!!erros.professores}
              {...register('professores', { required: 'Informe pelo menos um professor' })}
            />
            <Form.Text>
              {inicial?.arquivada
                ? 'Os professores de uma matéria arquivada não podem ser alterados.'
                : 'E-mails de professores já cadastrados em Usuários.'}
            </Form.Text>
            <Form.Control.Feedback type="invalid">{erros.professores?.message}</Form.Control.Feedback>
          </Form.Group>
          <div className="d-flex gap-2">
            <Button type="submit" disabled={salvando}>
              Salvar
            </Button>
            <Link to={CAMINHO_MATERIAS} className="btn btn-outline-secondary">
              Cancelar
            </Link>
          </div>
        </Form>
      </Card.Body>
    </Card>
  );
}

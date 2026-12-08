import { Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link } from 'react-router';
import { CAMINHO_TIPOS } from './Voltar';
import { coresLivres } from './api';
import { Etiqueta } from './Etiqueta';

export interface DadosTipo {
  nome: string;
  cor: string;
  descricao: string;
}

interface Props {
  inicial: DadosTipo;
  /** Cores dos outros tipos, que não podem se repetir (RN003). */
  coresUsadas: string[];
  rotuloSalvar: string;
  salvando: boolean;
  aoSalvar: (dados: DadosTipo) => void;
}

const COR_VALIDA = /^#[0-9a-fA-F]{6}$/;

/** Formulário de nome, cor (paleta ou seletor livre, RN003) e descrição, com a prévia da etiqueta. */
export function FormularioTipo({ inicial, coresUsadas, rotuloSalvar, salvando, aoSalvar }: Props) {
  const {
    register,
    handleSubmit,
    watch,
    setValue,
    formState: { errors },
  } = useForm<DadosTipo>({ defaultValues: inicial });
  const nome = watch('nome');
  const cor = watch('cor');
  const escolher = (nova: string) =>
    setValue('cor', nova.toUpperCase(), { shouldValidate: true, shouldDirty: true });

  return (
    <Card className="shadow-sm" style={{ maxWidth: '36rem' }}>
      <Card.Body>
        <Form noValidate onSubmit={handleSubmit(aoSalvar)}>
          <Form.Group className="mb-3" controlId="tipo-nome">
            <Form.Label>Nome</Form.Label>
            <Form.Control
              maxLength={40}
              isInvalid={Boolean(errors.nome)}
              {...register('nome', { required: 'Digite o nome do tipo.' })}
            />
            <Form.Text>No máximo 40 caracteres. Não pode repetir o nome de outro tipo.</Form.Text>
            <Form.Control.Feedback type="invalid">{errors.nome?.message}</Form.Control.Feedback>
          </Form.Group>

          <Form.Group className="mb-3" controlId="tipo-cor">
            <Form.Label>Cor</Form.Label>
            <div className="d-flex flex-wrap gap-2 mb-2">
              {coresLivres(coresUsadas).map((opcao) => (
                <Button
                  key={opcao}
                  type="button"
                  aria-label={`Escolher a cor ${opcao}`}
                  onClick={() => escolher(opcao)}
                  style={{
                    backgroundColor: opcao,
                    borderColor: opcao,
                    width: '2.25rem',
                    height: '2.25rem',
                    outline: cor === opcao ? '3px solid #000' : undefined,
                  }}
                />
              ))}
            </div>
            <div className="d-flex gap-2 align-items-center">
              <Form.Control
                type="color"
                aria-label="Seletor livre de cor"
                value={COR_VALIDA.test(cor) ? cor : '#000000'}
                onChange={(evento) => escolher(evento.target.value)}
                style={{ width: '4rem' }}
              />
              <Form.Control
                aria-label="Código da cor"
                isInvalid={Boolean(errors.cor)}
                style={{ maxWidth: '10rem' }}
                {...register('cor', {
                  required: 'Escolha uma cor.',
                  pattern: { value: COR_VALIDA, message: 'Use o formato #RRGGBB.' },
                  validate: (valor) =>
                    !coresUsadas.includes(valor.toUpperCase()) || 'Outro tipo já usa esta cor.',
                })}
              />
              <Form.Control.Feedback type="invalid">{errors.cor?.message}</Form.Control.Feedback>
            </div>
            <Form.Text>Não pode repetir a cor de outro tipo.</Form.Text>
          </Form.Group>

          <Form.Group className="mb-3" controlId="tipo-descricao">
            <Form.Label>Descrição (opcional)</Form.Label>
            <Form.Control as="textarea" rows={2} maxLength={200} {...register('descricao')} />
          </Form.Group>

          <p className="mb-3">
            Prévia da etiqueta:{' '}
            <Etiqueta nome={nome} cor={COR_VALIDA.test(cor) ? cor : '#FFFFFF'} />
          </p>

          <div className="d-flex gap-2">
            <Button type="submit" disabled={salvando}>
              {rotuloSalvar}
            </Button>
            <Link to={CAMINHO_TIPOS} className="btn btn-outline-secondary">
              Cancelar
            </Link>
          </div>
        </Form>
      </Card.Body>
    </Card>
  );
}

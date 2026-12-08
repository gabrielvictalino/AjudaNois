import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Form, InputGroup } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useNavigate, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import {
  abrirChamada,
  caminhoChamada,
  caminhoPresencaSala,
  chaveChamadas,
  consultaAbertura,
  type FormaRegistro,
} from './api';
import { aulaComecou, consultaMural } from '../postagem/api';
import { Voltar } from './Voltar';

export const loader = ({ request }: LoaderFunctionArgs) => {
  const sala = new URL(request.url).searchParams.get('sala') ?? '';
  return Promise.all([
    clienteConsultas.ensureQueryData(consultaAbertura(sala)),
    clienteConsultas.ensureQueryData(consultaMural(sala)),
  ]);
};

interface Campos {
  titulo: string;
  forma: FormaRegistro;
  encerramento: 'quando-quiser' | 'tempo-limite';
  limiteHoras: number;
  aula: string;
}

/** Abertura da chamada (RN001 a RN003, RN006 e RN014). */
export function AbrirChamada() {
  const [parametros] = useSearchParams();
  const sala = parametros.get('sala') ?? '';
  const { data: abertura } = useSuspenseQuery(consultaAbertura(sala));
  const { data: postagens } = useSuspenseQuery(consultaMural(sala));
  const aulas = postagens.filter(
    (postagem) => postagem.modelo === 'AULA' && aulaComecou(postagem),
  );
  const aulaPedida = parametros.get('aula') ?? '';
  const navegar = useNavigate();
  const consultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const {
    register,
    handleSubmit,
    watch,
    formState: { errors },
  } = useForm<Campos>({
    defaultValues: {
      titulo: aulas.find((aula) => aula.identificador === aulaPedida)?.titulo ?? '',
      forma: 'PELO_LINK',
      encerramento: 'quando-quiser',
      limiteHoras: 2,
      aula: aulas.some((aula) => aula.identificador === aulaPedida) ? aulaPedida : '',
    },
  });
  const tempoLimite = watch('encerramento') === 'tempo-limite';

  const abrir = useMutation({
    mutationFn: (campos: Campos) =>
      abrirChamada({
        sala,
        titulo: campos.titulo.trim(),
        forma: campos.forma,
        limiteHoras: campos.encerramento === 'tempo-limite' ? Number(campos.limiteHoras) : null,
        aula: campos.aula || null,
      }),
    onSuccess: async ({ identificador }) => {
      await consultas.invalidateQueries({ queryKey: chaveChamadas });
      publicar('sucesso', 'Chamada aberta.');
      navegar(caminhoChamada(identificador));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const bloqueio =
    abertura.situacaoSala !== 'ATIVA'
      ? 'A sala está arquivada: não é possível abrir chamadas.'
      : null;

  return (
    <div>
      <Voltar sala={sala} />
      <h1 className="h3 mb-1">Abrir chamada</h1>
      <p className="text-secondary">{abertura.nomeSala}</p>

      {bloqueio && <Alert variant="secondary">{bloqueio}</Alert>}
      {!bloqueio && abertura.chamadaDeHoje && (
        <Alert variant="warning">
          A sala já tem uma chamada hoje.{' '}
          <Link to={caminhoChamada(abertura.chamadaDeHoje)}>Ver a chamada de hoje</Link>. Para abrir
          outra, cancele essa antes.
        </Alert>
      )}

      {!bloqueio && !abertura.chamadaDeHoje && (
        <Card className="shadow-sm" style={{ maxWidth: '40rem' }}>
          <Card.Body>
            <Form noValidate onSubmit={handleSubmit((campos) => abrir.mutate(campos))}>
              <Form.Group className="mb-3" controlId="titulo">
                <Form.Label>Título</Form.Label>
                <Form.Control
                  placeholder="Monitoria de hoje · Assunto"
                  isInvalid={!!errors.titulo}
                  {...register('titulo', {
                    validate: (valor) => valor.trim() !== '' || 'Informe o título da chamada',
                    maxLength: { value: 120, message: 'O título tem no máximo 120 caracteres' },
                  })}
                />
                <Form.Control.Feedback type="invalid">
                  {errors.titulo?.message}
                </Form.Control.Feedback>
              </Form.Group>

              <Form.Group className="mb-3" controlId="aula">
                <Form.Label>Aula ligada</Form.Label>
                <Form.Select {...register('aula')}>
                  <option value="">Nenhuma: chamada avulsa, só com o link</option>
                  {aulas.map((aula) => (
                    <option key={aula.identificador} value={aula.identificador}>
                      {aula.titulo}
                    </option>
                  ))}
                </Form.Select>
                <Form.Text>
                  Ligada a uma aula do mural, a chamada mostra o botão “Marcar presença” no cartão
                  da aula. Só aparecem as aulas que já começaram.
                </Form.Text>
              </Form.Group>

              <Form.Group className="mb-3">
                <Form.Label as="legend" className="fs-6">
                  Forma de registro
                </Form.Label>
                <Form.Check
                  type="radio"
                  id="forma-link"
                  value="PELO_LINK"
                  label="Pelo link: os alunos abrem o link e clicam em “Estou presente”"
                  {...register('forma')}
                />
                <Form.Check
                  type="radio"
                  id="forma-manual"
                  value="MANUAL"
                  label="Manual: sem link, você marca a presença de cada aluno"
                  {...register('forma')}
                />
                <Form.Text>A forma de registro não muda depois que a chamada é aberta.</Form.Text>
              </Form.Group>

              <Form.Group className="mb-3">
                <Form.Label as="legend" className="fs-6">
                  Encerramento
                </Form.Label>
                <Form.Check
                  type="radio"
                  id="encerrar-quando-quiser"
                  value="quando-quiser"
                  label="Quando eu encerrar (no máximo 24 horas)"
                  {...register('encerramento')}
                />
                <Form.Check
                  type="radio"
                  id="encerrar-tempo-limite"
                  value="tempo-limite"
                  label="Tempo limite"
                  {...register('encerramento')}
                />
                {tempoLimite && (
                  <InputGroup className="mt-2" style={{ maxWidth: '12rem' }} hasValidation>
                    <Form.Control
                      type="number"
                      min={1}
                      max={24}
                      aria-label="Horas"
                      isInvalid={!!errors.limiteHoras}
                      {...register('limiteHoras', {
                        valueAsNumber: true,
                        validate: (horas) =>
                          !tempoLimite ||
                          (Number.isInteger(horas) && horas >= 1 && horas <= 24) ||
                          'O tempo limite vai de 1 a 24 horas',
                      })}
                    />
                    <InputGroup.Text>horas</InputGroup.Text>
                    <Form.Control.Feedback type="invalid">
                      {errors.limiteHoras?.message}
                    </Form.Control.Feedback>
                  </InputGroup>
                )}
              </Form.Group>

              <div className="d-flex gap-2">
                <Button type="submit" disabled={abrir.isPending}>
                  Abrir chamada
                </Button>
                <Link to={caminhoPresencaSala(sala)} className="btn btn-outline-secondary">
                  Cancelar
                </Link>
              </div>
            </Form>
          </Card.Body>
        </Card>
      )}
    </div>
  );
}

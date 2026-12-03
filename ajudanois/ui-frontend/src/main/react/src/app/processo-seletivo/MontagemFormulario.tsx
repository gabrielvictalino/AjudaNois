import { useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Form } from 'react-bootstrap';
import { useFieldArray, useForm } from 'react-hook-form';
import { Link, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import {
  TIPOS_PERGUNTA,
  caminhoProcesso,
  consultaFormulario,
  salvarFormulario,
  tipoDeMarcar,
  type Pergunta,
  type TipoPergunta,
} from './api';
import { useAcao } from './useAcao';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaFormulario(params['id']!));

interface Campos {
  perguntas: { enunciado: string; tipo: TipoPergunta; obrigatoria: boolean; opcoes: string }[];
}

const NOVA: Campos['perguntas'][number] = {
  enunciado: '',
  tipo: 'TEXTO_CURTO',
  obrigatoria: true,
  opcoes: '',
};

/**
 * Montagem do formulário de inscrição (RN007 e RN008): cada vez que é salvo vira uma nova versão.
 * Depois que o primeiro aluno se inscreve, o formulário só pode ser lido.
 */
export function MontagemFormulario() {
  const { id = '' } = useParams();
  const { data: formulario } = useSuspenseQuery(consultaFormulario(id));
  const { register, control, handleSubmit, watch } = useForm<Campos>({
    values: {
      perguntas:
        formulario.perguntas.length > 0
          ? formulario.perguntas.map((pergunta) => ({
              enunciado: pergunta.enunciado,
              tipo: pergunta.tipo,
              obrigatoria: pergunta.obrigatoria,
              opcoes: pergunta.opcoes.join('\n'),
            }))
          : [NOVA],
    },
  });
  const { fields, append, remove, move } = useFieldArray({ control, name: 'perguntas' });
  const salvar = useAcao(
    (perguntas: Pergunta[]) => salvarFormulario(id, perguntas),
    'Formulário de inscrição salvo.',
    () => caminhoProcesso(id),
  );
  const bloqueado = formulario.bloqueado || !formulario.autorizacoes.montarFormulario;

  const enviar = handleSubmit((campos) =>
    salvar.mutate(
      campos.perguntas.map((pergunta) => ({
        enunciado: pergunta.enunciado.trim(),
        tipo: pergunta.tipo,
        obrigatoria: pergunta.obrigatoria,
        opcoes: tipoDeMarcar(pergunta.tipo)
          ? pergunta.opcoes
              .split('\n')
              .map((opcao) => opcao.trim())
              .filter(Boolean)
          : [],
      })),
    ),
  );

  return (
    <div>
      <Voltar para={caminhoProcesso(id)} rotulo={formulario.titulo} />
      <h1 className="h3 mb-1">Formulário de inscrição</h1>
      <p className="text-secondary mb-4">
        {formulario.versao > 0 ? `Versão ${formulario.versao}. ` : 'Ainda não montado. '}
        As perguntas aparecem para o aluno nesta ordem.
      </p>
      {formulario.bloqueado && (
        <Alert variant="info">
          O processo já recebeu inscrições ou foi encerrado: o formulário não pode mais mudar.
        </Alert>
      )}
      <Form noValidate onSubmit={enviar}>
        <fieldset disabled={bloqueado}>
          {fields.map((campo, indice) => {
            const tipo = watch(`perguntas.${indice}.tipo`);
            return (
              <Card key={campo.id} className="shadow-sm mb-3">
                <Card.Header className="bg-white d-flex justify-content-between align-items-center">
                  <span className="fw-semibold">Pergunta {indice + 1}</span>
                  <div className="d-flex gap-1">
                    <Button
                      size="sm"
                      variant="outline-secondary"
                      aria-label={`Subir a pergunta ${indice + 1}`}
                      disabled={indice === 0}
                      onClick={() => move(indice, indice - 1)}
                    >
                      ↑
                    </Button>
                    <Button
                      size="sm"
                      variant="outline-secondary"
                      aria-label={`Descer a pergunta ${indice + 1}`}
                      disabled={indice === fields.length - 1}
                      onClick={() => move(indice, indice + 1)}
                    >
                      ↓
                    </Button>
                    <Button
                      size="sm"
                      variant="outline-danger"
                      disabled={fields.length === 1}
                      onClick={() => remove(indice)}
                    >
                      Remover
                    </Button>
                  </div>
                </Card.Header>
                <Card.Body>
                  <Form.Group className="mb-3" controlId={`enunciado-${indice}`}>
                    <Form.Label>Enunciado</Form.Label>
                    <Form.Control
                      maxLength={300}
                      {...register(`perguntas.${indice}.enunciado`, { required: true })}
                    />
                  </Form.Group>
                  <div className="d-flex flex-wrap gap-4 align-items-center mb-2">
                    <Form.Group controlId={`tipo-${indice}`}>
                      <Form.Label>Tipo</Form.Label>
                      <Form.Select {...register(`perguntas.${indice}.tipo`)}>
                        {TIPOS_PERGUNTA.map((opcao) => (
                          <option key={opcao.valor} value={opcao.valor}>
                            {opcao.rotulo}
                          </option>
                        ))}
                      </Form.Select>
                    </Form.Group>
                    <Form.Check
                      className="mt-4"
                      id={`obrigatoria-${indice}`}
                      label="Obrigatória"
                      {...register(`perguntas.${indice}.obrigatoria`)}
                    />
                  </div>
                  {tipoDeMarcar(tipo) && (
                    <Form.Group controlId={`opcoes-${indice}`}>
                      <Form.Label>Opções (uma por linha, pelo menos duas)</Form.Label>
                      <Form.Control
                        as="textarea"
                        rows={3}
                        {...register(`perguntas.${indice}.opcoes`)}
                      />
                    </Form.Group>
                  )}
                </Card.Body>
              </Card>
            );
          })}
          {!bloqueado && (
            <div className="d-flex gap-2">
              <Button variant="outline-primary" onClick={() => append(NOVA)}>
                Adicionar pergunta
              </Button>
              <Button type="submit" disabled={salvar.isPending}>
                Salvar formulário
              </Button>
              <Link to={caminhoProcesso(id)} className="btn btn-outline-secondary">
                Cancelar
              </Link>
            </div>
          )}
        </fieldset>
      </Form>
    </div>
  );
}

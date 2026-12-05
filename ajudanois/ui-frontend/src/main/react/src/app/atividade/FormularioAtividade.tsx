import { Alert, Button, Card, Form, InputGroup } from 'react-bootstrap';
import { useFieldArray, useForm, type Control, type UseFormRegister } from 'react-hook-form';
import { Link } from 'react-router';
import {
  deMarcar,
  ROTULOS_TIPO,
  type DadosAtividade,
  type DadosQuestao,
  type QuestaoDetalhe,
  type RegraAtraso,
  type TipoPenalidade,
  type TipoQuestao,
} from './api';

interface CampoOpcao {
  texto: string;
  correta: boolean;
}

interface CampoQuestao {
  enunciado: string;
  tipo: TipoQuestao;
  pontos: string;
  opcoes: CampoOpcao[];
}

export interface CamposAtividade {
  titulo: string;
  instrucoes: string;
  prazo: string;
  questoes: CampoQuestao[];
  aceita: 'nao' | 'sim';
  penalidade: TipoPenalidade;
  percentualPorDia: string;
  notaMaxima: string;
  prazoFinal: string;
}

const questaoVazia = (): CampoQuestao => ({
  enunciado: '',
  tipo: 'MULTIPLA_ESCOLHA',
  pontos: '',
  opcoes: [
    { texto: '', correta: false },
    { texto: '', correta: false },
  ],
});

export const camposVazios = (): CamposAtividade => ({
  titulo: '',
  instrucoes: '',
  prazo: '',
  questoes: [questaoVazia()],
  aceita: 'nao',
  penalidade: 'NENHUMA',
  percentualPorDia: '',
  notaMaxima: '',
  prazoFinal: '',
});

const momento = (valor: string | null) => (valor ? valor.slice(0, 16) : '');

/** Converte a atividade guardada para os campos do formulário de edição. */
export function camposDaAtividade(dados: {
  titulo: string;
  instrucoes: string | null;
  prazo: string;
  questoes: QuestaoDetalhe[];
  atraso: RegraAtraso;
}): CamposAtividade {
  return {
    titulo: dados.titulo,
    instrucoes: dados.instrucoes ?? '',
    prazo: momento(dados.prazo),
    questoes: dados.questoes.map((questao) => ({
      enunciado: questao.enunciado,
      tipo: questao.tipo,
      pontos: String(questao.pontos).replace('.', ','),
      opcoes: questao.opcoes.map((texto, indice) => ({
        texto,
        correta: questao.gabarito.includes(indice),
      })),
    })),
    aceita: dados.atraso.aceita ? 'sim' : 'nao',
    penalidade: dados.atraso.penalidade,
    percentualPorDia: dados.atraso.percentualPorDia?.toString() ?? '',
    notaMaxima: dados.atraso.notaMaxima?.toString().replace('.', ',') ?? '',
    prazoFinal: momento(dados.atraso.prazoFinal),
  };
}

const numero = (texto: string) => Number(texto.trim().replace(',', '.'));

export function questoesDosCampos(campos: CamposAtividade): DadosQuestao[] {
  return campos.questoes.map((questao) => {
    const marcar = deMarcar(questao.tipo);
    return {
      enunciado: questao.enunciado.trim(),
      tipo: questao.tipo,
      pontos: numero(questao.pontos),
      opcoes: marcar ? questao.opcoes.map((opcao) => opcao.texto.trim()) : [],
      gabarito: marcar
        ? questao.opcoes.flatMap((opcao, indice) => (opcao.correta ? [indice] : []))
        : [],
    };
  });
}

export function regraDosCampos(campos: CamposAtividade): RegraAtraso {
  if (campos.aceita === 'nao') {
    return { aceita: false, penalidade: 'NENHUMA', percentualPorDia: null, notaMaxima: null, prazoFinal: null };
  }
  return {
    aceita: true,
    penalidade: campos.penalidade,
    percentualPorDia:
      campos.penalidade === 'PERCENTUAL_POR_DIA' ? numero(campos.percentualPorDia) : null,
    notaMaxima: campos.penalidade === 'NOTA_MAXIMA' ? numero(campos.notaMaxima) : null,
    prazoFinal: campos.prazoFinal || null,
  };
}

export function dadosDosCampos(campos: CamposAtividade): DadosAtividade {
  return {
    titulo: campos.titulo.trim(),
    instrucoes: campos.instrucoes.trim() || null,
    prazo: campos.prazo,
    questoes: questoesDosCampos(campos),
    atraso: regraDosCampos(campos),
  };
}

interface Props {
  inicial: CamposAtividade;
  rotuloEnviar: string;
  cancelar: string;
  enviando: boolean;
  questoesBloqueadas?: boolean;
  regrasBloqueadas?: boolean;
  onEnviar: (campos: CamposAtividade) => void;
}

const pontosValidos = (texto: string) => {
  const valor = numero(texto);
  return (
    (texto.trim() !== '' && Number.isFinite(valor) && valor > 0 && valor <= 1000) ||
    'Cada questão precisa valer mais que zero pontos'
  );
};

/**
 * Formulário da atividade, usado ao publicar e ao editar (RN002 a RN005, RN009, RN015 a RN017).
 * Na edição, as questões e as regras de atraso podem estar travadas por causa das entregas.
 */
export function FormularioAtividade({
  inicial,
  rotuloEnviar,
  cancelar,
  enviando,
  questoesBloqueadas = false,
  regrasBloqueadas = false,
  onEnviar,
}: Props) {
  const {
    register,
    control,
    handleSubmit,
    watch,
    setValue,
    formState: { errors },
  } = useForm<CamposAtividade>({ defaultValues: inicial });
  const questoes = useFieldArray({ control, name: 'questoes' });
  const aceita = watch('aceita') === 'sim';
  const penalidade = watch('penalidade');
  const valores = watch('questoes');
  const total = valores.reduce((soma, questao) => {
    const valor = numero(questao.pontos);
    return Number.isFinite(valor) ? soma + valor : soma;
  }, 0);

  return (
    <Form noValidate onSubmit={handleSubmit(onEnviar)}>
      <Card className="shadow-sm mb-3">
        <Card.Body>
          <Form.Group className="mb-3" controlId="titulo">
            <Form.Label>Título</Form.Label>
            <Form.Control
              isInvalid={!!errors.titulo}
              {...register('titulo', {
                validate: (valor) => valor.trim() !== '' || 'Informe o título da atividade',
                maxLength: { value: 120, message: 'O título tem no máximo 120 caracteres' },
              })}
            />
            <Form.Control.Feedback type="invalid">{errors.titulo?.message}</Form.Control.Feedback>
          </Form.Group>
          <Form.Group className="mb-3" controlId="instrucoes">
            <Form.Label>Instruções (opcional)</Form.Label>
            <Form.Control
              as="textarea"
              rows={3}
              isInvalid={!!errors.instrucoes}
              {...register('instrucoes', {
                maxLength: { value: 5000, message: 'As instruções têm no máximo 5000 caracteres' },
              })}
            />
            <Form.Control.Feedback type="invalid">{errors.instrucoes?.message}</Form.Control.Feedback>
          </Form.Group>
          <Form.Group controlId="prazo" style={{ maxWidth: '18rem' }}>
            <Form.Label>Prazo de entrega</Form.Label>
            <Form.Control
              type="datetime-local"
              isInvalid={!!errors.prazo}
              {...register('prazo', { required: 'Informe o prazo da atividade' })}
            />
            <Form.Control.Feedback type="invalid">{errors.prazo?.message}</Form.Control.Feedback>
          </Form.Group>
        </Card.Body>
      </Card>

      <div className="d-flex justify-content-between align-items-end mb-2">
        <h2 className="h5 mb-0">Questões</h2>
        <span className="text-secondary">
          Total: {total.toLocaleString('pt-BR', { maximumFractionDigits: 2 })} pontos
        </span>
      </div>
      {questoesBloqueadas && (
        <Alert variant="secondary">
          A atividade já tem entregas: as questões, os pontos e o gabarito não mudam mais.
        </Alert>
      )}
      <fieldset disabled={questoesBloqueadas}>
        {questoes.fields.map((campo, indice) => (
          <CampoQuestaoCartao
            key={campo.id}
            indice={indice}
            control={control}
            register={register}
            tipo={valores[indice]?.tipo ?? 'TEXTO_CURTO'}
            opcoes={valores[indice]?.opcoes ?? []}
            erros={errors.questoes?.[indice]}
            podeRemover={questoes.fields.length > 1}
            onRemover={() => questoes.remove(indice)}
            onMarcar={(opcao) => {
              const atual = valores[indice]!;
              const novas = atual.opcoes.map((item, posicao) => ({
                ...item,
                correta:
                  atual.tipo === 'MULTIPLA_ESCOLHA'
                    ? posicao === opcao
                    : posicao === opcao
                      ? !item.correta
                      : item.correta,
              }));
              setValue(`questoes.${indice}.opcoes`, novas, { shouldValidate: true });
            }}
          />
        ))}
        {questoes.fields.length < 50 && (
          <Button variant="outline-primary" className="mb-4" onClick={() => questoes.append(questaoVazia())}>
            Adicionar questão
          </Button>
        )}
      </fieldset>

      <Card className="shadow-sm mb-3">
        <Card.Body>
          <h2 className="h5">Entrega atrasada</h2>
          {regrasBloqueadas && (
            <Alert variant="secondary">
              Já há entrega atrasada: as regras de atraso não mudam mais; o prazo final só pode ser
              prorrogado.
            </Alert>
          )}
          <fieldset disabled={regrasBloqueadas}>
            <Form.Check
              type="radio"
              id="atraso-nao"
              value="nao"
              label="Não aceitar entrega depois do prazo"
              {...register('aceita')}
            />
            <Form.Check
              type="radio"
              id="atraso-sim"
              value="sim"
              label="Aceitar entrega atrasada"
              {...register('aceita')}
            />
            {aceita && (
              <div className="ms-4 mt-2">
                <Form.Check
                  type="radio"
                  id="penalidade-nenhuma"
                  value="NENHUMA"
                  label="Sem penalidade"
                  {...register('penalidade')}
                />
                <Form.Check
                  type="radio"
                  id="penalidade-dia"
                  value="PERCENTUAL_POR_DIA"
                  label="Desconto por dia de atraso"
                  {...register('penalidade')}
                />
                {penalidade === 'PERCENTUAL_POR_DIA' && (
                  <InputGroup className="my-2" style={{ maxWidth: '14rem' }} hasValidation>
                    <Form.Control
                      inputMode="numeric"
                      aria-label="Percentual por dia"
                      isInvalid={!!errors.percentualPorDia}
                      {...register('percentualPorDia', {
                        validate: (valor) =>
                          !aceita ||
                          penalidade !== 'PERCENTUAL_POR_DIA' ||
                          (/^\d+$/.test(valor.trim()) && numero(valor) >= 1 && numero(valor) <= 100) ||
                          'O percentual por dia de atraso é um número inteiro de 1 a 100',
                      })}
                    />
                    <InputGroup.Text>% por dia</InputGroup.Text>
                    <Form.Control.Feedback type="invalid">
                      {errors.percentualPorDia?.message}
                    </Form.Control.Feedback>
                  </InputGroup>
                )}
                <Form.Check
                  type="radio"
                  id="penalidade-maxima"
                  value="NOTA_MAXIMA"
                  label="Nota máxima para quem entrega atrasado"
                  {...register('penalidade')}
                />
                {penalidade === 'NOTA_MAXIMA' && (
                  <Form.Group className="my-2" style={{ maxWidth: '14rem' }} controlId="nota-maxima">
                    <Form.Control
                      inputMode="decimal"
                      placeholder="Ex.: 7"
                      aria-label="Nota máxima"
                      isInvalid={!!errors.notaMaxima}
                      {...register('notaMaxima', {
                        validate: (valor) =>
                          !aceita ||
                          penalidade !== 'NOTA_MAXIMA' ||
                          (valor.trim() !== '' && numero(valor) >= 0 && numero(valor) <= 10) ||
                          'A nota máxima vai de 0 a 10',
                      })}
                    />
                    <Form.Control.Feedback type="invalid">
                      {errors.notaMaxima?.message}
                    </Form.Control.Feedback>
                  </Form.Group>
                )}
              </div>
            )}
          </fieldset>
          {aceita && (
            <Form.Group className="mt-2" style={{ maxWidth: '18rem' }} controlId="prazo-final">
              <Form.Label>Prazo final para atrasadas (opcional)</Form.Label>
              <Form.Control type="datetime-local" isInvalid={!!errors.prazoFinal}
                {...register('prazoFinal', {
                  validate: (valor, campos) => {
                    if (!valor) return true;
                    if (valor <= campos.prazo && !(valor === inicial.prazoFinal && campos.prazo === inicial.prazo)) {
                      return 'O prazo final precisa ser posterior ao prazo de entrega';
                    }
                    return !regrasBloqueadas || (!!inicial.prazoFinal && valor >= inicial.prazoFinal)
                      || 'Depois da primeira entrega atrasada, o prazo final só pode ser prorrogado ou retirado';
                  },
                })}
              />
              <Form.Control.Feedback type="invalid">{errors.prazoFinal?.message}</Form.Control.Feedback>
            </Form.Group>
          )}
        </Card.Body>
      </Card>

      <div className="d-flex gap-2">
        <Button type="submit" disabled={enviando}>
          {rotuloEnviar}
        </Button>
        <Link to={cancelar} className="btn btn-outline-secondary">
          Cancelar
        </Link>
      </div>
    </Form>
  );
}

interface PropsQuestao {
  indice: number;
  control: Control<CamposAtividade>;
  register: UseFormRegister<CamposAtividade>;
  tipo: TipoQuestao;
  opcoes: CampoOpcao[];
  erros?: { enunciado?: { message?: string }; pontos?: { message?: string }; opcoes?: unknown };
  podeRemover: boolean;
  onRemover: () => void;
  onMarcar: (opcao: number) => void;
}

function CampoQuestaoCartao({
  indice,
  control,
  register,
  tipo,
  opcoes,
  erros,
  podeRemover,
  onRemover,
  onMarcar,
}: PropsQuestao) {
  const lista = useFieldArray({ control, name: `questoes.${indice}.opcoes` });
  const marcar = deMarcar(tipo);
  const marcadas = opcoes.filter((opcao) => opcao.correta).length;
  const gabaritoInvalido = marcar && (tipo === 'MULTIPLA_ESCOLHA' ? marcadas !== 1 : marcadas === 0);

  return (
    <Card className="shadow-sm mb-3">
      <Card.Body>
        <div className="d-flex justify-content-between align-items-center mb-2">
          <h3 className="h6 mb-0">Questão {indice + 1}</h3>
          {podeRemover && (
            <Button variant="link" size="sm" className="text-danger p-0" onClick={onRemover}>
              Remover questão
            </Button>
          )}
        </div>
        <Form.Group className="mb-2" controlId={`questao-${indice}-enunciado`}>
          <Form.Label>Enunciado</Form.Label>
          <Form.Control
            as="textarea"
            rows={2}
            isInvalid={!!erros?.enunciado}
            {...register(`questoes.${indice}.enunciado`, {
              validate: (valor) => valor.trim() !== '' || 'Informe o enunciado da questão',
              maxLength: { value: 1000, message: 'O enunciado tem no máximo 1000 caracteres' },
            })}
          />
          <Form.Control.Feedback type="invalid">{erros?.enunciado?.message}</Form.Control.Feedback>
        </Form.Group>
        <div className="d-flex flex-wrap gap-3 mb-2">
          <Form.Group controlId={`questao-${indice}-tipo`}>
            <Form.Label>Tipo</Form.Label>
            <Form.Select {...register(`questoes.${indice}.tipo`)}>
              {(Object.keys(ROTULOS_TIPO) as TipoQuestao[]).map((opcao) => (
                <option key={opcao} value={opcao}>
                  {ROTULOS_TIPO[opcao]}
                </option>
              ))}
            </Form.Select>
          </Form.Group>
          <Form.Group controlId={`questao-${indice}-pontos`} style={{ maxWidth: '9rem' }}>
            <Form.Label>Pontos</Form.Label>
            <Form.Control
              inputMode="decimal"
              isInvalid={!!erros?.pontos}
              {...register(`questoes.${indice}.pontos`, { validate: pontosValidos })}
            />
            <Form.Control.Feedback type="invalid">{erros?.pontos?.message}</Form.Control.Feedback>
          </Form.Group>
        </div>
        {marcar && (
          <div>
            <Form.Label className="d-block">
              Alternativas{' '}
              <span className="small text-secondary">
                (marque {tipo === 'MULTIPLA_ESCOLHA' ? 'a correta' : 'as corretas'})
              </span>
            </Form.Label>
            {lista.fields.map((campo, posicao) => (
              <InputGroup key={campo.id} className="mb-2">
                <InputGroup.Text>
                  <Form.Check
                    type={tipo === 'MULTIPLA_ESCOLHA' ? 'radio' : 'checkbox'}
                    aria-label={`Alternativa ${posicao + 1} correta`}
                    checked={opcoes[posicao]?.correta ?? false}
                    onChange={() => onMarcar(posicao)}
                  />
                </InputGroup.Text>
                <Form.Control
                  aria-label={`Alternativa ${posicao + 1}`}
                  {...register(`questoes.${indice}.opcoes.${posicao}.texto`, {
                    validate: (valor) => !marcar || valor.trim() !== '' || 'Preencha a alternativa',
                  })}
                />
                {lista.fields.length > 2 && (
                  <Button variant="outline-secondary" onClick={() => lista.remove(posicao)}>
                    Remover
                  </Button>
                )}
              </InputGroup>
            ))}
            {lista.fields.length < 10 && (
              <Button
                variant="link"
                size="sm"
                className="px-0"
                onClick={() => lista.append({ texto: '', correta: false })}
              >
                Adicionar alternativa
              </Button>
            )}
            {gabaritoInvalido && (
              <div className="small text-danger">
                {tipo === 'MULTIPLA_ESCOLHA'
                  ? 'Marque exatamente uma alternativa correta na múltipla escolha'
                  : 'Marque o gabarito das questões de marcar'}
              </div>
            )}
          </div>
        )}
        {tipo === 'TEXTO_CURTO' && (
          <p className="small text-secondary mb-0">Resposta de até 300 caracteres, corrigida por quem gerencia.</p>
        )}
        {tipo === 'TEXTO_LONGO' && (
          <p className="small text-secondary mb-0">Resposta de até 5000 caracteres, corrigida por quem gerencia.</p>
        )}
        {tipo === 'ENVIO_PDF' && (
          <p className="small text-secondary mb-0">O aluno envia um PDF de até 5 MB, corrigido por quem gerencia.</p>
        )}
      </Card.Body>
    </Card>
  );
}

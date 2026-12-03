import { useQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Form, Spinner } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link } from 'react-router';
import { mensagemErro, useAutenticacao } from '../../d5';
import { consultaMateriasParaSala, type DadosSala, type MateriaOpcao, type Pessoa } from './api';

export interface ValoresSala {
  nome: string;
  materia: string;
  descricao: string;
  professores: string[];
  maximoMonitores: string;
}

interface Props {
  inicial: ValoresSala;
  /** Na edição: a matéria atual (que pode não estar mais entre as opções) e os professores da sala. */
  materiaAtual?: { identificador: string; codigo: string; nome: string };
  professoresAtuais?: Pessoa[];
  /** Na edição, a matéria só muda antes de monitores e de processo seletivo (RN003). */
  materiaBloqueada?: boolean;
  criacao: boolean;
  rotuloSalvar: string;
  salvando: boolean;
  cancelarPara: string;
  aoSalvar: (dados: DadosSala) => void;
}

/**
 * Formulário da sala, usado na criação e na edição: nome (RN002), matéria (RN003), descrição,
 * professores que lecionam a matéria (RN004) e máximo de monitores (RN005).
 */
export function FormularioSala({
  inicial,
  materiaAtual,
  professoresAtuais = [],
  materiaBloqueada = false,
  criacao,
  rotuloSalvar,
  salvando,
  cancelarPara,
  aoSalvar,
}: Props) {
  const { usuario } = useAutenticacao();
  const materias = useQuery(consultaMateriasParaSala);
  const {
    register,
    handleSubmit,
    watch,
    setValue,
    setError,
    clearErrors,
    formState: { errors },
  } = useForm<ValoresSala>({ defaultValues: inicial });

  const materiaEscolhida = watch('materia');
  const professoresEscolhidos = watch('professores');

  const opcoes: MateriaOpcao[] = [...(materias.data ?? [])];
  if (materiaAtual && !opcoes.some((opcao) => opcao.identificador === materiaAtual.identificador)) {
    opcoes.unshift({ ...materiaAtual, professores: [] });
  }
  const materia = opcoes.find((opcao) => opcao.identificador === materiaEscolhida);

  // Quem pode ser professor da sala: quem já está nela e quem leciona a matéria escolhida (RN004).
  const candidatos = new Map<string, Pessoa>();
  for (const pessoa of [...professoresAtuais, ...(materia?.professores ?? [])]) {
    if (!(criacao && pessoa.email === usuario)) {
      candidatos.set(pessoa.email, pessoa);
    }
  }

  const alternar = (email: string, marcado: boolean) => {
    const atuais = new Set(professoresEscolhidos);
    if (marcado) atuais.add(email);
    else atuais.delete(email);
    setValue('professores', [...atuais], { shouldDirty: true });
    clearErrors('professores');
  };

  const enviar = (valores: ValoresSala) => {
    // Na edição, a sala precisa continuar com pelo menos um professor (RN004).
    if (!criacao && valores.professores.length === 0) {
      setError('professores', { message: 'Deixe pelo menos um professor na sala.' });
      return;
    }
    aoSalvar({
      nome: valores.nome.trim(),
      // O select desabilitado (matéria bloqueada) não envia valor: fica a matéria atual.
      materia: valores.materia || inicial.materia,
      descricao: valores.descricao.trim() || null,
      professores: valores.professores,
      maximoMonitores: Number(valores.maximoMonitores),
    });
  };

  return (
    <Card className="shadow-sm" style={{ maxWidth: '42rem' }}>
      <Card.Body>
        {materias.isError && <Alert variant="danger">{mensagemErro(materias.error)}</Alert>}
        <Form noValidate onSubmit={handleSubmit(enviar)}>
          <Form.Group className="mb-3" controlId="sala-nome">
            <Form.Label>Nome</Form.Label>
            <Form.Control
              maxLength={60}
              placeholder="Ex.: Algoritmos · Turma A"
              isInvalid={Boolean(errors.nome)}
              {...register('nome', {
                required: 'Digite o nome da sala.',
                validate: (valor) => valor.trim().length > 0 || 'Digite o nome da sala.',
              })}
            />
            <Form.Text>No máximo 60 caracteres. Duas salas podem ter o mesmo nome.</Form.Text>
            <Form.Control.Feedback type="invalid">{errors.nome?.message}</Form.Control.Feedback>
          </Form.Group>

          <Form.Group className="mb-3" controlId="sala-materia">
            <Form.Label>Matéria</Form.Label>
            {materias.isPending ? (
              <div>
                <Spinner animation="border" size="sm" role="status" />
              </div>
            ) : (
              <Form.Select
                isInvalid={Boolean(errors.materia)}
                disabled={materiaBloqueada}
                {...register('materia', { required: 'Escolha a matéria da sala.' })}
              >
                <option value="">Escolha a matéria</option>
                {opcoes.map((opcao) => (
                  <option key={opcao.identificador} value={opcao.identificador}>
                    {opcao.codigo} · {opcao.nome}
                  </option>
                ))}
              </Form.Select>
            )}
            <Form.Text>
              {materiaBloqueada
                ? 'A matéria não muda mais: a sala já tem monitores.'
                : 'Só aparecem as matérias ativas que você pode usar.'}
            </Form.Text>
            <Form.Control.Feedback type="invalid">{errors.materia?.message}</Form.Control.Feedback>
            {!materias.isPending && opcoes.length === 0 && (
              <Alert variant="warning" className="mt-2 mb-0">
                Você não leciona nenhuma matéria ativa. Peça à coordenação para incluir você numa matéria.
              </Alert>
            )}
          </Form.Group>

          <Form.Group className="mb-3" controlId="sala-descricao">
            <Form.Label>Descrição (opcional)</Form.Label>
            <Form.Control
              as="textarea"
              rows={2}
              maxLength={500}
              placeholder="Ex.: Monitoria às terças e quintas"
              {...register('descricao')}
            />
          </Form.Group>

          <fieldset className="mb-3">
            <legend className="form-label fs-6 mb-1">Professores</legend>
            {criacao && (
              <p className="small text-secondary mb-2">
                Você entra na sala como professor. Marque outros professores que lecionam a matéria, se
                quiser.
              </p>
            )}
            {candidatos.size === 0 ? (
              <p className="small text-secondary mb-0">
                {materia ? 'Nenhum outro professor leciona esta matéria.' : 'Escolha a matéria primeiro.'}
              </p>
            ) : (
              [...candidatos.values()].map((pessoa) => (
                <Form.Check
                  key={pessoa.email}
                  id={`professor-${pessoa.email}`}
                  type="checkbox"
                  label={`${pessoa.nome} (${pessoa.email})`}
                  checked={professoresEscolhidos.includes(pessoa.email)}
                  onChange={(evento) => alternar(pessoa.email, evento.target.checked)}
                />
              ))
            )}
            {errors.professores && (
              <div className="invalid-feedback d-block">{errors.professores.message}</div>
            )}
          </fieldset>

          <Form.Group className="mb-4" controlId="sala-maximo">
            <Form.Label>Máximo de monitores</Form.Label>
            <Form.Control
              type="number"
              min={0}
              step={1}
              style={{ maxWidth: '8rem' }}
              isInvalid={Boolean(errors.maximoMonitores)}
              {...register('maximoMonitores', {
                required: 'Informe o máximo de monitores.',
                validate: (valor) =>
                  /^\d+$/.test(valor.trim()) || 'Use um número inteiro igual ou maior que zero.',
              })}
            />
            <Form.Text>
              Com zero, a sala não recebe monitores. Reduzir o máximo não remove ninguém, só bloqueia novas
              alocações.
            </Form.Text>
            <Form.Control.Feedback type="invalid">{errors.maximoMonitores?.message}</Form.Control.Feedback>
          </Form.Group>

          <div className="d-flex gap-2">
            <Button type="submit" disabled={salvando}>
              {rotuloSalvar}
            </Button>
            <Link to={cancelarPara} className="btn btn-outline-secondary">
              Cancelar
            </Link>
          </div>
        </Form>
      </Card.Body>
    </Card>
  );
}

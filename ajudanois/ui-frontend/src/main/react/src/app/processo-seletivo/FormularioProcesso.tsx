import { Button, Card, Col, Form, Row } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link } from 'react-router';
import {
  CAMINHO_PROCESSOS,
  semestreAtual,
  type DadosProcesso,
  type MateriaComSalas,
  type Processo,
} from './api';

interface Campos {
  titulo: string;
  materia: string;
  semestre: string;
  vagas: string;
  inicio: string;
  fim: string;
  salas: string[];
  notaMinima: string;
  descricao: string;
}

interface Props {
  materias: MateriaComSalas[];
  inicial?: Processo;
  salvando: boolean;
  aoSalvar: (dados: DadosProcesso) => void;
}

/** O dia de hoje no fuso do navegador, no formato do campo de data (AAAA-MM-DD). */
function hoje(): string {
  const agora = new Date();
  const doisDigitos = (numero: number) => String(numero).padStart(2, '0');
  return `${agora.getFullYear()}-${doisDigitos(agora.getMonth() + 1)}-${doisDigitos(agora.getDate())}`;
}

/** Dados do processo (RN001 a RN006), usados no cadastro e na edição. */
export function FormularioProcesso({ materias, inicial, salvando, aoSalvar }: Props) {
  const { register, handleSubmit, watch, formState } = useForm<Campos>({
    values: {
      titulo: inicial?.titulo ?? '',
      materia: inicial?.materia ?? '',
      semestre: inicial?.semestre ?? semestreAtual(),
      vagas: inicial ? String(inicial.vagas) : '1',
      inicio: inicial?.inicio ?? '',
      fim: inicial?.fim ?? '',
      salas: inicial?.salas.map((sala) => sala.identificador) ?? [],
      notaMinima: inicial?.notaMinima != null ? String(inicial.notaMinima) : '',
      descricao: inicial?.descricao ?? '',
    },
  });
  const erros = formState.errors;
  const materiaEscolhida = watch('materia');
  const salas = materias.find((materia) => materia.identificador === materiaEscolhida)?.salas ?? [];

  // RN002: os lugares livres nas salas marcadas, mais as vagas já preenchidas, limitam as vagas.
  const salasMarcadas = [watch('salas')].flat().filter(Boolean);
  const salasConhecidas = new Map(
    [...(materiaEscolhida === inicial?.materia ? inicial.salas : []), ...salas].map((sala) => [
      sala.identificador,
      sala,
    ]),
  );
  const limiteVagas = salasMarcadas.reduce((total, id) => {
    const sala = salasConhecidas.get(id);
    return total + (sala?.ativa ? Math.max(0, sala.maximoMonitores - sala.monitores) : 0);
  }, inicial?.vagasPreenchidas ?? 0);

  const enviar = handleSubmit((campos) =>
    aoSalvar({
      titulo: campos.titulo.trim(),
      materia: campos.materia,
      semestre: campos.semestre.trim(),
      vagas: Number(campos.vagas),
      inicio: campos.inicio,
      fim: campos.fim,
      salas: [campos.salas].flat().filter(Boolean),
      notaMinima: campos.notaMinima.trim() ? Number(campos.notaMinima.replace(',', '.')) : null,
      descricao: campos.descricao.trim() || null,
    }),
  );

  return (
    <Card className="shadow-sm">
      <Card.Body>
        <Form noValidate onSubmit={enviar}>
          <Form.Group className="mb-3" controlId="titulo">
            <Form.Label>Título</Form.Label>
            <Form.Control
              isInvalid={!!erros.titulo}
              {...register('titulo', {
                required: 'Informe o título',
                maxLength: { value: 120, message: 'Use até 120 caracteres' },
              })}
            />
            <Form.Control.Feedback type="invalid">{erros.titulo?.message}</Form.Control.Feedback>
          </Form.Group>
          <Row>
            <Col md={8}>
              <Form.Group className="mb-3" controlId="materia">
                <Form.Label>Matéria</Form.Label>
                <Form.Select
                  isInvalid={!!erros.materia}
                  {...register('materia', { required: 'Escolha a matéria' })}
                >
                  <option value="">Escolha…</option>
                  {materias.map((materia) => (
                    <option key={materia.identificador} value={materia.identificador}>
                      {materia.codigo} - {materia.nome}
                    </option>
                  ))}
                </Form.Select>
                <Form.Control.Feedback type="invalid">
                  {erros.materia?.message}
                </Form.Control.Feedback>
              </Form.Group>
            </Col>
            <Col md={4}>
              <Form.Group className="mb-3" controlId="semestre">
                <Form.Label>Semestre</Form.Label>
                <Form.Control
                  isInvalid={!!erros.semestre}
                  {...register('semestre', {
                    required: 'Informe o semestre',
                    pattern: { value: /^\d{4}\.[12]$/, message: 'Escreva como 2027.1' },
                  })}
                />
                <Form.Control.Feedback type="invalid">
                  {erros.semestre?.message}
                </Form.Control.Feedback>
              </Form.Group>
            </Col>
          </Row>
          <Row>
            <Col md={4}>
              <Form.Group className="mb-3" controlId="inicio">
                <Form.Label>Início das inscrições</Form.Label>
                <Form.Control
                  type="date"
                  min={hoje()}
                  isInvalid={!!erros.inicio}
                  {...register('inicio', {
                    required: 'Informe o início',
                    // RN002: uma nova data de início não fica no passado; a que já estava pode continuar.
                    validate: (inicio) =>
                      inicio >= hoje() ||
                      inicio === inicial?.inicio ||
                      'As inscrições não podem começar antes de hoje',
                  })}
                />
                <Form.Control.Feedback type="invalid">
                  {erros.inicio?.message}
                </Form.Control.Feedback>
              </Form.Group>
            </Col>
            <Col md={4}>
              <Form.Group className="mb-3" controlId="fim">
                <Form.Label>Fim das inscrições</Form.Label>
                <Form.Control
                  type="date"
                  isInvalid={!!erros.fim}
                  {...register('fim', { required: 'Informe o fim' })}
                />
                <Form.Control.Feedback type="invalid">{erros.fim?.message}</Form.Control.Feedback>
              </Form.Group>
            </Col>
            <Col md={2}>
              <Form.Group className="mb-3" controlId="vagas">
                <Form.Label>Vagas</Form.Label>
                <Form.Control
                  type="number"
                  min={1}
                  isInvalid={!!erros.vagas}
                  {...register('vagas', {
                    required: 'Informe as vagas',
                    min: { value: 1, message: 'Pelo menos 1' },
                    validate: (vagas) =>
                      salasMarcadas.length === 0 ||
                      Number(vagas) <= limiteVagas ||
                      `No máximo ${limiteVagas}, pelos lugares livres nas salas`,
                  })}
                />
                <Form.Control.Feedback type="invalid">{erros.vagas?.message}</Form.Control.Feedback>
              </Form.Group>
            </Col>
            <Col md={2}>
              <Form.Group className="mb-3" controlId="notaMinima">
                <Form.Label>Nota mínima</Form.Label>
                <Form.Control
                  inputMode="decimal"
                  placeholder="opcional"
                  {...register('notaMinima')}
                />
              </Form.Group>
            </Col>
          </Row>
          <fieldset className="mb-3">
            <legend className="form-label fs-6">Salas do Classroom</legend>
            {!materiaEscolhida && (
              <p className="text-secondary small mb-0">Escolha a matéria para ver as salas.</p>
            )}
            {materiaEscolhida && salas.length === 0 && (
              <p className="text-secondary small mb-0">
                A matéria não tem sala ativa de que você participe.
              </p>
            )}
            {salas.map((sala) => (
              <Form.Check
                key={sala.identificador}
                id={`sala-${sala.identificador}`}
                value={sala.identificador}
                label={`${sala.nome} (${sala.monitores}/${sala.maximoMonitores} monitores)`}
                {...register('salas')}
              />
            ))}
            {salasMarcadas.length > 0 && (
              <p className="text-secondary small mb-0">
                Máximo de vagas com as salas marcadas: {limiteVagas}
              </p>
            )}
          </fieldset>
          <Form.Group className="mb-4" controlId="descricao">
            <Form.Label>Descrição</Form.Label>
            <Form.Control
              as="textarea"
              rows={3}
              isInvalid={!!erros.descricao}
              {...register('descricao', {
                maxLength: { value: 500, message: 'Use até 500 caracteres' },
              })}
            />
            <Form.Control.Feedback type="invalid">{erros.descricao?.message}</Form.Control.Feedback>
          </Form.Group>
          <div className="d-flex gap-2">
            <Button type="submit" disabled={salvando}>
              Salvar
            </Button>
            <Link
              to={
                inicial
                  ? `/selecao/processo-seletivo/${inicial.identificador}/visualizacao`
                  : CAMINHO_PROCESSOS
              }
              className="btn btn-outline-secondary"
            >
              Cancelar
            </Link>
          </div>
        </Form>
      </Card.Body>
    </Card>
  );
}

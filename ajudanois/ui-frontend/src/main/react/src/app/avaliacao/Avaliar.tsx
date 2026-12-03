import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Col, Form, Row } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useNavigate, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import { consultaSala } from '../sala/api';
import { CabecalhoSala } from '../sala/CabecalhoSala';
import {
  CAMINHO_MINHAS,
  chaveAvaliacoes,
  consultaAvaliar,
  enviarAvaliacao,
  formatarData,
  TEXTO_TAMANHO,
} from './api';
import { PostadaDoAluno } from './PostadaDoAluno';

export const loader = async ({ request }: LoaderFunctionArgs) => {
  const sala = new URL(request.url).searchParams.get('sala') ?? '';
  await clienteConsultas.ensureQueryData(consultaSala(sala));
  return clienteConsultas.ensureQueryData(consultaAvaliar(sala));
};

interface Dados {
  monitor: string;
  texto: string;
}

/**
 * Aba "Avaliar" da sala (F13): a avaliação avulsa do monitor, só com texto, uma por mês (RN002 e
 * RN003), e a avaliação postada pelo professor, quando houver (RN005).
 */
export function Avaliar() {
  const [parametros] = useSearchParams();
  const sala = parametros.get('sala') ?? '';
  const { data: pagina } = useSuspenseQuery(consultaAvaliar(sala));
  const navigate = useNavigate();
  const cliente = useQueryClient();
  const { publicar } = useNotificacoes();
  const {
    register,
    handleSubmit,
    watch,
    formState: { errors },
  } = useForm<Dados>({ values: { monitor: pagina.monitores[0]?.email ?? '', texto: '' } });
  const texto = watch('texto') ?? '';
  const enviar = useMutation({
    mutationFn: (dados: Dados) => enviarAvaliacao(sala, dados.monitor, dados.texto.trim()),
    onSuccess: async () => {
      publicar('sucesso', 'Avaliação enviada. Ela é anônima: quem lê não vê o seu nome.');
      await cliente.invalidateQueries({ queryKey: chaveAvaliacoes });
      navigate(CAMINHO_MINHAS);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const podeEnviar =
    pagina.alunoDaSala && pagina.salaAtiva && pagina.monitores.length > 0 && !pagina.proximoEnvio;

  return (
    <CabecalhoSala id={sala}>
      {() => (
        <Row className="g-4">
          <Col lg={7}>
            <Card className="shadow-sm">
              <Card.Header className="bg-white fw-semibold">Fazer uma avaliação</Card.Header>
              <Card.Body>
                <p className="text-secondary">
                  Diga o que você acha do monitor. A avaliação é anônima: o professor e a coordenação
                  leem como “Aluno anônimo”, e o monitor não vê. Você pode enviar uma por mês nesta
                  sala.
                </p>
                {!pagina.alunoDaSala && (
                  <Alert variant="secondary">Só os alunos da sala avaliam o monitor.</Alert>
                )}
                {pagina.alunoDaSala && !pagina.salaAtiva && (
                  <Alert variant="secondary">
                    A sala não está ativa: as avaliações ficam só para leitura.
                  </Alert>
                )}
                {pagina.alunoDaSala && pagina.monitores.length === 0 && (
                  <Alert variant="secondary">A sala ainda não tem monitor para avaliar.</Alert>
                )}
                {pagina.proximoEnvio && (
                  <Alert variant="info">
                    Você já enviou uma avaliação nesta sala neste mês. Poderá enviar outra a partir de{' '}
                    <strong>{formatarData(pagina.proximoEnvio)}</strong>. Suas avaliações ficam em{' '}
                    <Link to={CAMINHO_MINHAS}>Ver avaliações anônimas</Link>.
                  </Alert>
                )}
                {podeEnviar && (
                  <Form noValidate onSubmit={handleSubmit((dados) => enviar.mutate(dados))}>
                    <Form.Group className="mb-3" controlId="monitor">
                      <Form.Label>Monitor avaliado</Form.Label>
                      <Form.Select {...register('monitor', { required: 'Escolha o monitor' })} isInvalid={!!errors.monitor}>
                        {pagina.monitores.map((monitor) => (
                          <option key={monitor.email} value={monitor.email}>
                            {monitor.nome}
                          </option>
                        ))}
                      </Form.Select>
                      <Form.Control.Feedback type="invalid">{errors.monitor?.message}</Form.Control.Feedback>
                    </Form.Group>
                    <Form.Group className="mb-3" controlId="texto">
                      <Form.Label>Sua avaliação</Form.Label>
                      <Form.Control
                        as="textarea"
                        rows={5}
                        maxLength={TEXTO_TAMANHO}
                        placeholder="Por exemplo: explica bem, mas às vezes começa a monitoria atrasado."
                        isInvalid={!!errors.texto}
                        {...register('texto', {
                          validate: (valor) => valor.trim().length > 0 || 'Escreva a avaliação',
                        })}
                      />
                      <Form.Control.Feedback type="invalid">{errors.texto?.message}</Form.Control.Feedback>
                      <Form.Text>
                        {texto.length} de {TEXTO_TAMANHO} caracteres
                      </Form.Text>
                    </Form.Group>
                    <Button type="submit" disabled={enviar.isPending}>
                      Enviar avaliação
                    </Button>
                  </Form>
                )}
              </Card.Body>
            </Card>
          </Col>
          <Col lg={5}>
            <PostadaDoAluno postada={pagina.postada} alunoDaSala={pagina.alunoDaSala} />
          </Col>
        </Row>
      )}
    </CabecalhoSala>
  );
}

import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Col, Form, Row } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useNavigate, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import { formatarMedia } from '../historico-academico/api';
import { BadgeSituacao } from '../processo-seletivo/BadgeSituacao';
import { caminhoProcesso, chaveProcessos, formatarData } from '../processo-seletivo/api';
import {
  caminhoMinhaInscricao,
  chaveInscricoes,
  consultaFormularioInscricao,
  inscrever,
  type ArquivoEnviado,
  type FormularioInscricao,
  type Resposta,
} from './api';
import { CampoPergunta, nomeCampo, type Respostas } from './CampoPergunta';
import { Voltar } from './Voltar';

export const loader = ({ request }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(
    consultaFormularioInscricao(new URL(request.url).searchParams.get('processo') ?? ''),
  );

/** Separa as respostas digitadas ou marcadas dos PDFs escolhidos. */
function paraEnvio(formulario: FormularioInscricao, valores: Respostas) {
  const respostas: Resposta[] = [];
  const arquivos: ArquivoEnviado[] = [];
  for (const pergunta of formulario.perguntas) {
    const valor = valores[nomeCampo(pergunta.numero)];
    if (pergunta.tipo === 'ENVIO_ARQUIVO') {
      const arquivo = valor instanceof FileList ? valor[0] : undefined;
      if (arquivo) arquivos.push({ pergunta: pergunta.numero, arquivo });
      continue;
    }
    const lista = (Array.isArray(valor) ? valor : typeof valor === 'string' ? [valor] : [])
      .map((texto) => texto.trim())
      .filter((texto) => texto !== '');
    if (lista.length > 0) respostas.push({ pergunta: pergunta.numero, valores: lista });
  }
  return { respostas, arquivos };
}

/**
 * Formulário de inscrição (F03, RN008 a RN012): mostra os requisitos do aluno e as perguntas do
 * processo. Se o professor mudou o formulário enquanto o aluno respondia, a página recarrega a
 * versão nova (RN012).
 */
export function InclusaoInscricao() {
  const [parametros] = useSearchParams();
  const processo = parametros.get('processo') ?? '';
  const consulta = consultaFormularioInscricao(processo);
  const { data: formulario } = useSuspenseQuery(consulta);
  const navegar = useNavigate();
  const consultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<Respostas>();

  const enviar = useMutation({
    mutationFn: (valores: Respostas) => {
      const { respostas, arquivos } = paraEnvio(formulario, valores);
      return inscrever(processo, formulario.versaoFormulario, respostas, arquivos);
    },
    onSuccess: async ({ identificador }) => {
      await consultas.invalidateQueries({ queryKey: chaveInscricoes });
      await consultas.invalidateQueries({ queryKey: chaveProcessos });
      publicar('sucesso', 'Inscrição enviada. Acompanhe a situação por aqui.');
      navegar(caminhoMinhaInscricao(identificador));
    },
    onError: async (erro) => {
      publicar('erro', mensagemErro(erro));
      // RN012: se o formulário mudou, a página passa a mostrar a versão nova.
      await consultas.invalidateQueries({ queryKey: consulta.queryKey });
    },
  });

  const bloqueada = formulario.impedimento !== null;

  return (
    <div>
      <Voltar />
      <div className="mb-4">
        <h1 className="h3 mb-1">Inscrição: {formulario.titulo}</h1>
        <div className="d-flex gap-2 align-items-center text-secondary">
          <BadgeSituacao situacao={formulario.situacao} />
          <span>
            {formulario.materiaCodigo} - {formulario.materiaNome} · {formulario.semestre} · inscrições
            de {formatarData(formulario.inicio)} a {formatarData(formulario.fim)}
          </span>
        </div>
      </div>

      <Row className="g-3">
        <Col lg={4} className="order-lg-2">
          <Card className="shadow-sm">
            <Card.Header className="bg-white fw-semibold">Requisitos</Card.Header>
            <Card.Body>
              <dl className="mb-0">
                <dt>Histórico deste semestre</dt>
                <dd>
                  {formulario.historicoValido ? (
                    'Enviado'
                  ) : (
                    <Link to="/selecao/historico-academico/visualizacao">Enviar o histórico</Link>
                  )}
                </dd>
                <dt>Sua média na matéria</dt>
                <dd>{formulario.media == null ? '—' : formatarMedia(formulario.media)}</dd>
                <dt>Nota mínima do processo</dt>
                <dd>{formulario.notaMinima ?? 'Não exige'}</dd>
              </dl>
            </Card.Body>
          </Card>
          <Link to={caminhoProcesso(formulario.processo)} className="btn btn-link px-0 mt-2">
            Ver a página do processo
          </Link>
        </Col>
        <Col lg={8}>
          {bloqueada && (
            <Alert variant="warning">
              <Alert.Heading as="h2" className="h6">
                Você ainda não pode se inscrever neste processo
              </Alert.Heading>
              <p className="mb-0">{formulario.impedimento}</p>
            </Alert>
          )}
          <Card className="shadow-sm">
            <Card.Header className="bg-white fw-semibold">
              Formulário (versão {formulario.versaoFormulario})
            </Card.Header>
            <Card.Body>
              {formulario.descricao && <p className="text-secondary">{formulario.descricao}</p>}
              <Form noValidate onSubmit={handleSubmit((valores) => enviar.mutate(valores))}>
                <fieldset disabled={bloqueada || enviar.isPending}>
                  {formulario.perguntas.map((pergunta) => (
                    <CampoPergunta
                      key={`${formulario.versaoFormulario}-${pergunta.numero}`}
                      pergunta={pergunta}
                      register={register}
                      errors={errors}
                      tamanhoMaximo={formulario.tamanhoMaximoArquivo}
                    />
                  ))}
                  <p className="small text-secondary">
                    <span className="text-danger">*</span> Pergunta obrigatória.
                  </p>
                  <div className="d-flex gap-2">
                    <Button type="submit">
                      {enviar.isPending ? 'Enviando…' : 'Enviar inscrição'}
                    </Button>
                    <Link to="/selecao/inscricao/pesquisa" className="btn btn-outline-secondary">
                      Cancelar
                    </Link>
                  </div>
                </fieldset>
              </Form>
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </div>
  );
}

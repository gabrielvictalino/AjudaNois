import { useMutation, useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { useNavigate, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import {
  ANEXO_MAXIMO,
  caminhoConversa,
  chaveConversas,
  consultaMensagem,
  editarMensagem,
  formatarTamanho,
  lerArquivo,
  TEXTO_MAXIMO,
} from './api';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaMensagem(params['id']!));

interface Dados {
  texto: string;
  anexoAtual: 'manter' | 'remover' | 'trocar';
  novoAnexo: FileList | null;
}

/** RN007: o autor altera o texto e troca ou remove o anexo; as leituras são zeradas. */
export function AlteracaoMensagem() {
  const { id = '' } = useParams();
  const { data } = useSuspenseQuery(consultaMensagem(id));
  const mensagem = data.agregado;
  const navigate = useNavigate();
  const { publicar } = useNotificacoes();
  const voltarPara = caminhoConversa(mensagem.conversa, mensagem.identificador);
  const {
    register,
    handleSubmit,
    watch,
    setError,
    formState: { errors },
  } = useForm<Dados>({
    defaultValues: { texto: mensagem.texto ?? '', anexoAtual: 'manter', novoAnexo: null },
  });
  const opcaoAnexo = watch('anexoAtual');

  const salvar = useMutation({
    mutationFn: async (dados: Dados) => {
      const arquivo = dados.anexoAtual === 'trocar' ? dados.novoAnexo?.[0] : undefined;
      const anexo = arquivo ? await lerArquivo(arquivo) : null;
      return editarMensagem(id, {
        texto: dados.texto,
        manterAnexo: dados.anexoAtual === 'manter',
        anexoNome: anexo?.nome,
        anexoTipo: anexo?.tipoConteudo,
        anexoConteudo: anexo?.conteudo,
      });
    },
    onSuccess: async () => {
      publicar('sucesso', 'Mensagem editada. Quem já tinha lido vai ver de novo como não lida.');
      await clienteConsultas.invalidateQueries({ queryKey: chaveConversas });
      navigate(voltarPara);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const aoSalvar = handleSubmit((dados) => {
    const arquivo = dados.anexoAtual === 'trocar' ? dados.novoAnexo?.[0] : undefined;
    if (dados.anexoAtual === 'trocar' && !arquivo) {
      setError('novoAnexo', { message: 'Escolha o novo arquivo.' });
      return;
    }
    if (arquivo && arquivo.size > ANEXO_MAXIMO) {
      setError('novoAnexo', { message: 'O anexo tem no máximo 10 MB.' });
      return;
    }
    const ficaComAnexo = (dados.anexoAtual === 'manter' && mensagem.anexo) || arquivo;
    if (!dados.texto.trim() && !ficaComAnexo) {
      setError('texto', { message: 'A mensagem precisa ter texto ou anexo.' });
      return;
    }
    salvar.mutate(dados);
  });

  return (
    <div>
      <Voltar para={voltarPara} rotulo="Conversa" />
      <h1 className="h3 mb-4">Editar mensagem</h1>
      {!data.autorizacoes.alterar && (
        <Alert variant="warning">Esta mensagem não pode mais ser editada por você.</Alert>
      )}
      <Card className="shadow-sm">
        <Card.Body>
          <Form onSubmit={aoSalvar} noValidate>
            <Form.Group className="mb-3" controlId="texto">
              <Form.Label>Texto</Form.Label>
              <Form.Control
                as="textarea"
                rows={4}
                maxLength={TEXTO_MAXIMO}
                isInvalid={!!errors.texto}
                {...register('texto', {
                  maxLength: {
                    value: TEXTO_MAXIMO,
                    message: 'O texto tem no máximo 2.000 caracteres.',
                  },
                })}
              />
              <Form.Control.Feedback type="invalid">{errors.texto?.message}</Form.Control.Feedback>
            </Form.Group>
            <Form.Group className="mb-3">
              <Form.Label>Anexo</Form.Label>
              {mensagem.anexo ? (
                <p className="mb-2">
                  Atual: {mensagem.anexo.nome} ({formatarTamanho(mensagem.anexo.tamanhoEmBytes)})
                </p>
              ) : (
                <p className="mb-2 text-secondary">Sem anexo.</p>
              )}
              <Form.Check
                type="radio"
                id="anexo-manter"
                value="manter"
                label={mensagem.anexo ? 'Manter o anexo' : 'Continuar sem anexo'}
                {...register('anexoAtual')}
              />
              {mensagem.anexo && (
                <Form.Check
                  type="radio"
                  id="anexo-remover"
                  value="remover"
                  label="Remover o anexo"
                  {...register('anexoAtual')}
                />
              )}
              <Form.Check
                type="radio"
                id="anexo-trocar"
                value="trocar"
                label={mensagem.anexo ? 'Trocar por outro arquivo' : 'Anexar um arquivo'}
                {...register('anexoAtual')}
              />
              {opcaoAnexo === 'trocar' && (
                <>
                  <Form.Control
                    type="file"
                    className="mt-2"
                    isInvalid={!!errors.novoAnexo}
                    {...register('novoAnexo')}
                  />
                  <Form.Control.Feedback type="invalid">
                    {errors.novoAnexo?.message}
                  </Form.Control.Feedback>
                </>
              )}
            </Form.Group>
            <div className="d-flex gap-2">
              <Button type="submit" disabled={salvar.isPending || !data.autorizacoes.alterar}>
                Salvar
              </Button>
              <Button variant="outline-secondary" onClick={() => navigate(voltarPara)}>
                Cancelar
              </Button>
            </div>
          </Form>
        </Card.Body>
      </Card>
    </div>
  );
}

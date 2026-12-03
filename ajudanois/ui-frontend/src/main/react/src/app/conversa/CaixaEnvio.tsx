import { useMutation } from '@tanstack/react-query';
import { Alert, Button, CloseButton, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import {
  ANEXO_MAXIMO,
  chaveConversas,
  enviarMensagem,
  lerArquivo,
  TEXTO_MAXIMO,
  type Mensagem,
} from './api';

interface Props {
  conversa: string;
  resposta: Mensagem | null;
  aoCancelarResposta: () => void;
}

interface Dados {
  texto: string;
  anexo: FileList | null;
}

/** Envio de mensagem com texto, anexo ou os dois (RN005), respondendo outra, se escolhida (RN006). */
export function CaixaEnvio({ conversa, resposta, aoCancelarResposta }: Props) {
  const { publicar } = useNotificacoes();
  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors },
  } = useForm<Dados>({ defaultValues: { texto: '', anexo: null } });

  const enviar = useMutation({
    mutationFn: async (dados: Dados) => {
      const arquivo = dados.anexo?.[0];
      return enviarMensagem(conversa, {
        texto: dados.texto,
        anexo: arquivo ? await lerArquivo(arquivo) : null,
        respostaA: resposta?.identificador ?? null,
      });
    },
    onSuccess: async () => {
      reset();
      aoCancelarResposta();
      await clienteConsultas.invalidateQueries({ queryKey: chaveConversas });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const aoEnviar = handleSubmit((dados) => {
    const arquivo = dados.anexo?.[0];
    if (!dados.texto.trim() && !arquivo) {
      setError('texto', { message: 'Escreva uma mensagem ou escolha um anexo.' });
      return;
    }
    if (arquivo && arquivo.size > ANEXO_MAXIMO) {
      setError('anexo', { message: 'O anexo tem no máximo 10 MB.' });
      return;
    }
    enviar.mutate(dados);
  });

  return (
    <Form onSubmit={aoEnviar} noValidate className="border-top pt-3">
      {resposta && (
        <Alert
          variant="light"
          className="d-flex justify-content-between align-items-start py-2 small"
        >
          <span>
            Respondendo a <strong>{resposta.autor.nome}</strong>:{' '}
            {resposta.texto ?? resposta.anexo?.nome}
          </span>
          <CloseButton aria-label="Cancelar resposta" onClick={aoCancelarResposta} />
        </Alert>
      )}
      <Form.Group className="mb-2" controlId="texto-mensagem">
        <Form.Label className="visually-hidden">Mensagem</Form.Label>
        <Form.Control
          as="textarea"
          rows={3}
          placeholder="Escreva sua mensagem"
          maxLength={TEXTO_MAXIMO}
          isInvalid={!!errors.texto}
          {...register('texto', {
            maxLength: { value: TEXTO_MAXIMO, message: 'O texto tem no máximo 2.000 caracteres.' },
          })}
        />
        <Form.Control.Feedback type="invalid">{errors.texto?.message}</Form.Control.Feedback>
      </Form.Group>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-2">
        <Form.Group controlId="anexo-mensagem" style={{ maxWidth: '22rem' }}>
          <Form.Label className="visually-hidden">Anexo</Form.Label>
          <Form.Control type="file" size="sm" isInvalid={!!errors.anexo} {...register('anexo')} />
          <Form.Control.Feedback type="invalid">{errors.anexo?.message}</Form.Control.Feedback>
          <Form.Text>Um arquivo de até 10 MB (opcional).</Form.Text>
        </Form.Group>
        <Button type="submit" disabled={enviar.isPending}>
          {enviar.isPending ? 'Enviando…' : 'Enviar'}
        </Button>
      </div>
    </Form>
  );
}

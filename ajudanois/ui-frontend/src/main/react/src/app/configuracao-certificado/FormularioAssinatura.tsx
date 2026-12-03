import { useState, type ChangeEvent } from 'react';
import { Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link } from 'react-router';
import { PreviaAssinatura } from './PreviaAssinatura';
import { CAMINHO_CONFIGURACOES, type Assinatura, type ImagemAssinatura } from './api';

const TAMANHO_MAXIMO = 500 * 1024;
const TEXTO_MAXIMO = 100;
const ERRO_IMAGEM = 'A imagem da assinatura deve ser PNG ou JPG de até 500 KB';

interface Props {
  inicial: Assinatura;
  salvando: boolean;
  aoSalvar: (assinatura: Assinatura) => void;
}

/** Lê o arquivo escolhido como base64, sem o prefixo `data:`. */
function lerImagem(arquivo: File): Promise<ImagemAssinatura> {
  return new Promise((resolver, rejeitar) => {
    const leitor = new FileReader();
    leitor.onload = () => {
      const endereco = String(leitor.result);
      resolver({
        tipo: arquivo.type as ImagemAssinatura['tipo'],
        conteudo: endereco.slice(endereco.indexOf(',') + 1),
      });
    };
    leitor.onerror = () => rejeitar(leitor.error);
    leitor.readAsDataURL(arquivo);
  });
}

/** Formulário da assinatura, com a prévia ao lado (RN001). */
export function FormularioAssinatura({ inicial, salvando, aoSalvar }: Props) {
  const { register, handleSubmit, watch, formState } = useForm({
    values: { nome: inicial.nome, cargo: inicial.cargo },
  });
  const [imagem, setImagem] = useState<ImagemAssinatura | null>(inicial.imagem);
  const [erroImagem, setErroImagem] = useState<string | null>(null);
  const erros = formState.errors;

  const escolherImagem = async (evento: ChangeEvent<HTMLInputElement>) => {
    const arquivo = evento.target.files?.[0];
    if (!arquivo) return;
    if (!['image/png', 'image/jpeg'].includes(arquivo.type) || arquivo.size > TAMANHO_MAXIMO) {
      setErroImagem(ERRO_IMAGEM);
      evento.target.value = '';
      return;
    }
    setErroImagem(null);
    setImagem(await lerImagem(arquivo));
  };

  const campoTexto = (rotulo: string) => ({
    required: `Informe o ${rotulo}`,
    validate: (valor: string) => valor.trim() !== '' || `Informe o ${rotulo}`,
    maxLength: { value: TEXTO_MAXIMO, message: `Até ${TEXTO_MAXIMO} caracteres` },
  });

  return (
    <Card className="shadow-sm">
      <Card.Body>
        <Form
          noValidate
          onSubmit={handleSubmit((campos) =>
            aoSalvar({ identificador: inicial.identificador, ...campos, imagem }),
          )}
        >
          <Form.Group className="mb-3" controlId="nome">
            <Form.Label>Nome</Form.Label>
            <Form.Control isInvalid={!!erros.nome} {...register('nome', campoTexto('nome'))} />
            <Form.Control.Feedback type="invalid">{erros.nome?.message}</Form.Control.Feedback>
          </Form.Group>
          <Form.Group className="mb-3" controlId="cargo">
            <Form.Label>Cargo</Form.Label>
            <Form.Control isInvalid={!!erros.cargo} {...register('cargo', campoTexto('cargo'))} />
            <Form.Control.Feedback type="invalid">{erros.cargo?.message}</Form.Control.Feedback>
          </Form.Group>
          <Form.Group className="mb-3" controlId="imagem">
            <Form.Label>Imagem da assinatura (opcional)</Form.Label>
            <Form.Control
              type="file"
              accept="image/png,image/jpeg"
              isInvalid={!!erroImagem}
              onChange={escolherImagem}
            />
            <Form.Text>
              PNG ou JPG de até 500 KB. Sem imagem, o certificado mostra o nome escrito.
            </Form.Text>
            <Form.Control.Feedback type="invalid">{erroImagem}</Form.Control.Feedback>
            {imagem && (
              <div>
                <Button variant="link" className="px-0" onClick={() => setImagem(null)}>
                  Tirar a imagem
                </Button>
              </div>
            )}
          </Form.Group>
          <p className="fw-semibold mb-2">Prévia</p>
          <div className="mb-4">
            <PreviaAssinatura
              assinatura={{
                nome: watch('nome') || 'Nome',
                cargo: watch('cargo') || 'Cargo',
                imagem,
              }}
            />
          </div>
          <div className="d-flex gap-2">
            <Button type="submit" disabled={salvando}>
              Salvar assinatura
            </Button>
            <Link to={CAMINHO_CONFIGURACOES} className="btn btn-outline-secondary">
              Cancelar
            </Link>
          </div>
        </Form>
      </Card.Body>
    </Card>
  );
}

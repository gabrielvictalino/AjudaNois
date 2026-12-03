import { Form } from 'react-bootstrap';
import type { FieldErrors, UseFormRegister } from 'react-hook-form';
import type { PerguntaNumerada } from '../processo-seletivo/api';

export type Respostas = Record<string, string | string[] | FileList | null | undefined>;

export const nomeCampo = (numero: number) => `r${numero}`;

/** Uma pergunta do formulário de inscrição, com o campo do tipo dela (F02, tipos de pergunta). */
export function CampoPergunta({
  pergunta,
  register,
  errors,
  tamanhoMaximo,
}: {
  pergunta: PerguntaNumerada;
  register: UseFormRegister<Respostas>;
  errors: FieldErrors<Respostas>;
  tamanhoMaximo: number;
}) {
  const nome = nomeCampo(pergunta.numero);
  const erro = errors[nome]?.message as string | undefined;
  const obrigatoria = pergunta.obrigatoria ? 'Responda a esta pergunta.' : false;
  const id = `pergunta-${pergunta.numero}`;
  const rotulo = (
    <>
      {pergunta.numero}. {pergunta.enunciado}
      {pergunta.obrigatoria && <span className="text-danger"> *</span>}
    </>
  );

  switch (pergunta.tipo) {
    case 'TEXTO_CURTO':
    case 'TEXTO_LONGO':
      return (
        <Form.Group className="mb-4" controlId={id}>
          <Form.Label className="fw-semibold">{rotulo}</Form.Label>
          <Form.Control
            {...(pergunta.tipo === 'TEXTO_LONGO' ? { as: 'textarea' as const, rows: 4 } : {})}
            isInvalid={Boolean(erro)}
            {...register(nome, {
              validate: (valor) =>
                !pergunta.obrigatoria || String(valor ?? '').trim() !== '' || 'Responda a esta pergunta.',
              maxLength: { value: 4000, message: 'A resposta tem no máximo 4000 caracteres.' },
            })}
          />
          <Form.Control.Feedback type="invalid">{erro}</Form.Control.Feedback>
        </Form.Group>
      );
    case 'MULTIPLA_ESCOLHA':
    case 'CAIXAS_SELECAO': {
      const radio = pergunta.tipo === 'MULTIPLA_ESCOLHA';
      return (
        <Form.Group className="mb-4">
          <Form.Label as="div" className="fw-semibold">
            {rotulo}
            <span className="fw-normal text-secondary small">
              {radio ? ' (marque uma opção)' : ' (marque uma ou mais opções)'}
            </span>
          </Form.Label>
          {pergunta.opcoes.map((opcao, indice) => (
            <Form.Check
              key={opcao}
              id={`${id}-${indice}`}
              type={radio ? 'radio' : 'checkbox'}
              label={opcao}
              value={opcao}
              isInvalid={Boolean(erro)}
              {...register(nome, {
                validate: (valor) => {
                  const marcadas = Array.isArray(valor) ? valor : valor ? [valor] : [];
                  return !pergunta.obrigatoria || marcadas.length > 0 || 'Marque uma opção.';
                },
              })}
            />
          ))}
          {erro && <div className="invalid-feedback d-block">{erro}</div>}
        </Form.Group>
      );
    }
    case 'ENVIO_ARQUIVO':
      return (
        <Form.Group className="mb-4" controlId={id}>
          <Form.Label className="fw-semibold">{rotulo}</Form.Label>
          <Form.Control
            type="file"
            accept="application/pdf,.pdf"
            isInvalid={Boolean(erro)}
            {...register(nome, {
              validate: (valor) => {
                const arquivo = valor instanceof FileList ? valor[0] : undefined;
                if (!arquivo) return obrigatoria || true;
                if (!arquivo.name.toLowerCase().endsWith('.pdf')) return 'Envie um arquivo PDF.';
                if (arquivo.size > tamanhoMaximo) return 'O PDF tem no máximo 5 MB.';
                return true;
              },
            })}
          />
          <Form.Text>Arquivo PDF de até 5 MB.</Form.Text>
          <Form.Control.Feedback type="invalid">{erro}</Form.Control.Feedback>
        </Form.Group>
      );
  }
}

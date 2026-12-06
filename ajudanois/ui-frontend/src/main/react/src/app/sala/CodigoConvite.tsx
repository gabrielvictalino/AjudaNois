import { useMutation, useQueryClient } from '@tanstack/react-query';
import { QRCodeSVG } from 'qrcode.react';
import { Button, Card, Form } from 'react-bootstrap';
import { mensagemErro, useNotificacoes } from '../../d5';
import { chaveSalas, gerarCodigo, linkEntrada, type Sala } from './api';

export function CodigoConvite({ sala }: { sala: Sala }) {
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const novo = useMutation({
    mutationFn: () => gerarCodigo(sala.identificador),
    onSuccess: async ({ codigo }) => {
      publicar('sucesso', `Código novo: ${codigo}. O código anterior deixou de valer.`);
      await clienteConsultas.invalidateQueries({ queryKey: chaveSalas });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
  const codigo = sala.codigoConvite ?? '';
  const link = linkEntrada(codigo);

  return (
    <Card className="shadow-sm mb-4">
      <Card.Header className="bg-white fw-semibold">Código de convite e QR Code</Card.Header>
      <Card.Body>
        <p className="display-6 font-monospace mb-1" aria-label="Código de convite">
          {codigo}
        </p>
        <p className="small text-secondary">
          O aluno digita o código em "Entrar com código" ou lê o QR Code abaixo, que leva ao mesmo
          código:
        </p>
        <div className="d-flex justify-content-center p-3 mb-3 bg-white border rounded">
          <QRCodeSVG
            value={link}
            size={160}
            role="img"
            aria-label={`QR Code de convite da sala ${sala.nome}`}
          />
        </div>
        <Form.Control readOnly value={link} aria-label="Link do QR Code" className="mb-3 small" />
        <div className="d-flex flex-wrap gap-2">
          <Button
            variant="outline-secondary"
            size="sm"
            onClick={() =>
              navigator.clipboard
                ?.writeText(link)
                .then(() => publicar('sucesso', 'Link copiado.'))
                .catch(() => publicar('erro', 'Não foi possível copiar o link.'))
            }
          >
            Copiar link
          </Button>
          {sala.autorizacoes.gerarCodigo && (
            <Button
              variant="outline-warning"
              size="sm"
              disabled={novo.isPending}
              onClick={() => {
                if (window.confirm('Tem certeza? O código e o QR Code atuais deixam de valer.')) {
                  novo.mutate();
                }
              }}
            >
              Gerar novo código
            </Button>
          )}
        </div>
      </Card.Body>
    </Card>
  );
}

/** Página de participantes (aba Pessoas): professores, monitores, alunos, convites e código. */

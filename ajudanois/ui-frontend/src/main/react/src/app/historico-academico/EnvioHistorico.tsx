import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useNavigate } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { chaveHistorico, enviarHistorico, PDF_TESTE, TAMANHO_MAXIMO } from './api';
import { CAMINHO_CONFERENCIA, CAMINHO_HISTORICO, Voltar } from './Voltar';

interface DadosEnvio {
  arquivos: FileList;
}

/** Envio do PDF do histórico (RN002 a RN004); as disciplinas extraídas vão para a conferência. */
export function EnvioHistorico() {
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<DadosEnvio>();

  const enviar = useMutation({
    mutationFn: (arquivo: File) => enviarHistorico(arquivo),
    onSuccess: async (envio) => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveHistorico });
      publicar('sucesso', `${envio.disciplinas.length} disciplina(s) aprovada(s) encontrada(s). Confira antes de confirmar.`, 1);
      navegar(CAMINHO_CONFERENCIA);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Enviar histórico</h1>
      <p className="text-secondary mb-4">
        Use o PDF do histórico emitido pela instituição, com texto selecionável. O sistema confere a
        matrícula e separa as disciplinas com situação "Aprovado"; antes de salvar, você confere a
        lista.
      </p>
      <Card className="shadow-sm" style={{ maxWidth: '36rem' }}>
        <Card.Body>
          <Form noValidate onSubmit={handleSubmit((dados) => enviar.mutate(dados.arquivos[0]!))}>
            <Form.Group className="mb-3" controlId="historico-arquivo">
              <Form.Label>PDF do histórico</Form.Label>
              <Form.Control
                type="file"
                accept="application/pdf,.pdf"
                isInvalid={Boolean(errors.arquivos)}
                {...register('arquivos', {
                  validate: (arquivos) => {
                    const arquivo = arquivos?.[0];
                    if (!arquivo) {
                      return 'Escolha o PDF do histórico.';
                    }
                    if (!arquivo.name.toLowerCase().endsWith('.pdf')) {
                      return 'O histórico precisa ser um arquivo PDF.';
                    }
                    if (arquivo.size > TAMANHO_MAXIMO) {
                      return 'O PDF do histórico tem no máximo 5 MB.';
                    }
                    return true;
                  },
                })}
              />
              <Form.Text>Arquivo PDF de até 5 MB.</Form.Text>
              <Form.Control.Feedback type="invalid">{errors.arquivos?.message}</Form.Control.Feedback>
            </Form.Group>
            <div className="border rounded p-2 mb-3">
              <a href={PDF_TESTE} download="historico-teste.pdf" className="btn btn-outline-primary btn-sm">
                Baixar histórico teste
              </a>
              <Form.Text className="d-block">
                Histórico de exemplo, de João Ricardo de Moura, matrícula 2024300050 (a do aluno de teste
                aluno@email.com). Baixe e escolha esse arquivo acima para testar o envio.
              </Form.Text>
            </div>
            <div className="d-flex gap-2">
              <Button type="submit" disabled={enviar.isPending}>
                {enviar.isPending ? 'Lendo o histórico…' : 'Enviar e conferir'}
              </Button>
              <Link to={CAMINHO_HISTORICO} className="btn btn-outline-secondary">
                Cancelar
              </Link>
            </div>
          </Form>
        </Card.Body>
      </Card>
    </div>
  );
}

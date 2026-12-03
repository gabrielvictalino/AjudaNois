import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Badge, Button, Card, Table } from 'react-bootstrap';
import { mensagemErro, useNotificacoes } from '../../d5';
import {
  chaveChamadas,
  formatarHora,
  marcarPresenca,
  retirarPresenca,
  type AlunoNaChamada,
  type Chamada,
} from './api';

/**
 * Lista de presentes e ausentes da chamada, com marcar e retirar presença à mão para quem gerencia
 * (RN007), mesmo com a chamada encerrada.
 */
export function ListaPresencas({ chamada }: { chamada: Chamada }) {
  const consultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const alterar = useMutation({
    mutationFn: (linha: AlunoNaChamada) =>
      linha.presente
        ? retirarPresenca(chamada.identificador, linha.aluno.email)
        : marcarPresenca(chamada.identificador, linha.aluno.email),
    onSuccess: async (_r, linha) => {
      publicar(
        'sucesso',
        linha.presente
          ? `Presença de ${linha.aluno.nome} retirada.`
          : `Presença de ${linha.aluno.nome} marcada.`,
      );
      await consultas.invalidateQueries({ queryKey: chaveChamadas });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
  const pode = chamada.autorizacoes.gerenciar && chamada.situacao !== 'CANCELADA';

  if (chamada.alunos.length === 0) {
    return <Card body className="text-secondary shadow-sm">A sala não tinha alunos quando a chamada foi aberta.</Card>;
  }

  return (
    <Card className="shadow-sm">
      <Table responsive className="mb-0 align-middle">
        <thead className="table-light">
          <tr>
            <th>Aluno</th>
            <th>Presença</th>
            <th>Registro</th>
            {pode && <th className="text-end">Ações</th>}
          </tr>
        </thead>
        <tbody>
          {chamada.alunos.map((linha) => (
            <tr key={linha.aluno.email}>
              <td>
                {linha.aluno.nome}
                {!linha.naSala && (
                  <Badge bg="light" text="dark" className="ms-2">
                    saiu da sala
                  </Badge>
                )}
              </td>
              <td>
                {linha.presente ? (
                  <Badge bg="success">Presente</Badge>
                ) : (
                  <Badge bg="warning" text="dark">
                    Ausente
                  </Badge>
                )}
              </td>
              <td className="small text-secondary">
                {linha.presente
                  ? linha.manual
                    ? `À mão por ${linha.responsavel?.nome ?? '—'}, às ${formatarHora(linha.registradaEm)}`
                    : `Pelo link, às ${formatarHora(linha.registradaEm)}`
                  : '—'}
              </td>
              {pode && (
                <td className="text-end">
                  <Button
                    size="sm"
                    variant={linha.presente ? 'outline-danger' : 'outline-success'}
                    disabled={alterar.isPending}
                    onClick={() => {
                      if (
                        !linha.presente ||
                        window.confirm(`Tem certeza que quer retirar a presença de ${linha.aluno.nome}?`)
                      ) {
                        alterar.mutate(linha);
                      }
                    }}
                  >
                    {linha.presente ? 'Retirar presença' : 'Marcar presença'}
                  </Button>
                </td>
              )}
            </tr>
          ))}
        </tbody>
      </Table>
    </Card>
  );
}

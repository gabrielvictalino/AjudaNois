import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Badge, Button, Card, Col, Row, Table } from 'react-bootstrap';
import { useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas as cliente, mensagemErro, useNotificacoes } from '../../d5';
import {
  chaveSalas,
  consultaSala,
  formatarData,
  removerAluno,
  type Pessoa,
  type SituacaoConvite,
} from './api';
import { CabecalhoSala } from './CabecalhoSala';

import { CodigoConvite } from './CodigoConvite';
import { ConviteEmail } from './ConviteEmail';
import { ListaPessoas } from './ListaPessoas';

const SITUACOES_CONVITE: Record<SituacaoConvite, { texto: string; cor: string }> = {
  PENDENTE: { texto: 'Pendente', cor: 'warning' },
  ACEITO: { texto: 'Aceito', cor: 'success' },
  RECUSADO: { texto: 'Recusado', cor: 'secondary' },
  EXPIRADO: { texto: 'Expirado', cor: 'light' },
};

export const loader = ({ params }: LoaderFunctionArgs) =>
  cliente.ensureQueryData(consultaSala(params['id']!));

export function ParticipantesSala() {
  const { id = '' } = useParams();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const remover = useMutation({
    mutationFn: (aluno: Pessoa) => removerAluno(id, aluno.email),
    onSuccess: async (_r, aluno) => {
      publicar('sucesso', `${aluno.nome} foi removido da sala. O histórico dele fica guardado.`);
      await clienteConsultas.invalidateQueries({ queryKey: chaveSalas });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <CabecalhoSala id={id}>
      {(sala) => {
        const a = sala.autorizacoes;
        return (
          <Row className="g-4">
            <Col lg={a.gerenciar ? 7 : 12}>
              <h2 className="h5 mb-3">Pessoas da sala</h2>
              <ListaPessoas
                titulo="Professores"
                pessoas={sala.professores}
                vazio="Nenhum professor."
              />
              <ListaPessoas
                titulo={
                  a.gerenciar ? `Monitores (máximo ${sala.maximoMonitores ?? 0})` : 'Monitores'
                }
                pessoas={sala.monitores}
                vazio="Nenhum monitor ainda. Os monitores entram pelo processo seletivo."
              />
              <ListaPessoas
                titulo="Alunos"
                pessoas={sala.alunos}
                vazio="Nenhum aluno ainda."
                acao={
                  a.removerAluno
                    ? (aluno) => (
                        <Button
                          size="sm"
                          variant="outline-danger"
                          disabled={remover.isPending}
                          onClick={() => {
                            if (
                              window.confirm(`Tem certeza que quer remover ${aluno.nome} da sala?`)
                            ) {
                              remover.mutate(aluno);
                            }
                          }}
                        >
                          Remover
                        </Button>
                      )
                    : undefined
                }
              />
            </Col>
            {a.gerenciar && (
              <Col lg={5}>
                {sala.situacao === 'ATIVA' && <CodigoConvite sala={sala} />}
                {a.convidar && <ConviteEmail sala={sala} />}
                <Card className="shadow-sm">
                  <Card.Header className="bg-white fw-semibold">Convites enviados</Card.Header>
                  {sala.convites.length === 0 ? (
                    <Card.Body className="text-secondary">Nenhum convite enviado.</Card.Body>
                  ) : (
                    <Table responsive size="sm" className="mb-0 align-middle">
                      <thead className="table-light">
                        <tr>
                          <th>Aluno</th>
                          <th>Vale até</th>
                          <th>Situação</th>
                        </tr>
                      </thead>
                      <tbody>
                        {sala.convites.map((convite) => (
                          <tr key={`${convite.aluno.email}-${convite.enviadoEm}`}>
                            <td>{convite.aluno.nome}</td>
                            <td>{formatarData(convite.validade)}</td>
                            <td>
                              <Badge
                                bg={SITUACOES_CONVITE[convite.situacao].cor}
                                text={
                                  convite.situacao === 'EXPIRADO' || convite.situacao === 'PENDENTE'
                                    ? 'dark'
                                    : undefined
                                }
                              >
                                {SITUACOES_CONVITE[convite.situacao].texto}
                              </Badge>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </Table>
                  )}
                </Card>
              </Col>
            )}
          </Row>
        );
      }}
    </CabecalhoSala>
  );
}

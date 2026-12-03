import { useQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Spinner } from 'react-bootstrap';
import { mensagemErro, useAutenticacao } from '../../d5';
import { papeisDe } from '../navegacao';
import { consultaSalas, formatarData } from './api';
import { TabelaSalas } from './TabelaSalas';
import { useAcoesSala } from './useAcoesSala';
import { Voltar } from './Voltar';

/**
 * Aba "Excluídas recentemente" (RN012), só da coordenação: as salas excluídas há até 30 dias, que
 * podem ser restauradas para a situação anterior.
 */
export function SalasExcluidas() {
  const { autorizacoes } = useAutenticacao();
  const coordenador = papeisDe(autorizacoes).includes('COORDENADOR');
  const consulta = useQuery({ ...consultaSalas({ aba: 'EXCLUIDAS' }), enabled: coordenador });
  const acoes = useAcoesSala();

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Salas excluídas recentemente</h1>
      <p className="text-secondary mb-4">
        A sala restaurada volta para a situação em que estava (ativa ou arquivada). Depois de 30 dias da
        exclusão, ela é apagada de vez.
      </p>
      {!coordenador ? (
        <Alert variant="warning">Somente a coordenação vê as salas excluídas.</Alert>
      ) : (
        <Card className="shadow-sm">
          <Card.Body className="p-0">
            {consulta.isPending && (
              <div className="p-4 text-center">
                <Spinner animation="border" role="status" />
              </div>
            )}
            {consulta.isError && (
              <Alert variant="danger" className="m-3">
                {mensagemErro(consulta.error)}
              </Alert>
            )}
            {consulta.data?.length === 0 && (
              <p className="text-secondary p-4 mb-0">Nenhuma sala excluída nos últimos 30 dias.</p>
            )}
            {consulta.data && consulta.data.length > 0 && (
              <TabelaSalas
                salas={consulta.data}
                gestor
                acoes={(sala) => (
                  <>
                    <span className="small text-secondary align-self-center">
                      até {formatarData(sala.prazoRestauracao)}
                    </span>
                    <Button
                      size="sm"
                      variant="outline-success"
                      disabled={acoes.pendente}
                      onClick={() => acoes.restaurar({ identificador: sala.identificador, nome: sala.nome })}
                    >
                      Restaurar
                    </Button>
                  </>
                )}
              />
            )}
          </Card.Body>
        </Card>
      )}
    </div>
  );
}

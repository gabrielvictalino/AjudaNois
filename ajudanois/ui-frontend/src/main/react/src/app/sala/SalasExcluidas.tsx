import { useSuspenseQuery } from '@tanstack/react-query';
import { Alert, Button, Card } from 'react-bootstrap';
import { clienteConsultas, useAutenticacao, usuarioAtual } from '../../d5';
import { papeisDe } from '../navegacao';
import { consultaSalas, formatarData } from './api';
import { TabelaSalas } from './TabelaSalas';
import { useAcoesSala } from './useAcoesSala';
import { Voltar } from './Voltar';

/**
 * Aba "Excluídas recentemente" (RN012), só da coordenação: as salas excluídas há até 30 dias, que
 * podem ser restauradas para a situação anterior.
 */
function ehCoordenador(autorizacoes: string[]) {
  return papeisDe(autorizacoes).includes('COORDENADOR');
}

/** Só a coordenação busca as excluídas; para os demais a lista fica vazia e a página avisa. */
function consultaExcluidas(coordenador: boolean) {
  const opcoes = consultaSalas({ aba: 'EXCLUIDAS' });
  return coordenador
    ? opcoes
    : { ...opcoes, queryKey: [...opcoes.queryKey, 'sem-acesso'], queryFn: async () => [] };
}

export const loader = () =>
  clienteConsultas.ensureQueryData(
    consultaExcluidas(ehCoordenador(usuarioAtual()?.autorizacoes ?? [])),
  );

export function SalasExcluidas() {
  const { autorizacoes } = useAutenticacao();
  const coordenador = ehCoordenador(autorizacoes);
  const consulta = useSuspenseQuery(consultaExcluidas(coordenador));
  const acoes = useAcoesSala();

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Salas excluídas recentemente</h1>
      <p className="text-secondary mb-4">
        A sala restaurada volta para a situação em que estava (ativa ou arquivada). Depois de 30
        dias da exclusão, ela é apagada de vez.
      </p>
      {!coordenador ? (
        <Alert variant="warning">Somente a coordenação vê as salas excluídas.</Alert>
      ) : (
        <Card className="shadow-sm">
          <Card.Body className="p-0">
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
                      onClick={() =>
                        acoes.restaurar({ identificador: sala.identificador, nome: sala.nome })
                      }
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

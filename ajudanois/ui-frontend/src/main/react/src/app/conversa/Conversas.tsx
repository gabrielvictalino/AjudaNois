import { useSuspenseQuery } from '@tanstack/react-query';
import { Card, Form, Nav } from 'react-bootstrap';
import { Link, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { CAMINHO_NOVA_CONVERSA, consultaConversas, type TipoConversa } from './api';
import { ListaConversas } from './ListaConversas';

const ABAS = [
  { valor: '', rotulo: 'Todas' },
  { valor: 'INDIVIDUAL', rotulo: 'Individuais' },
  { valor: 'CHAT_DA_SALA', rotulo: 'Chats das salas' },
] as const;

function consultaDaPagina(parametros: URLSearchParams) {
  const tipo = parametros.get('tipo') as TipoConversa | null;
  return consultaConversas({
    tipo: tipo || undefined,
    naoLidas: parametros.get('naoLidas') === 'true' || undefined,
  });
}

export const loader = ({ request }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaDaPagina(new URL(request.url).searchParams));

/**
 * Página da F07 - Canal de comunicação: as conversas de quem está logado, com as não lidas. A
 * conversa nova começa pelo avatar da pessoa, na página "Nova conversa".
 */
export function Conversas() {
  const [parametros, setParametros] = useSearchParams();
  const tipo = parametros.get('tipo') ?? '';
  const naoLidas = parametros.get('naoLidas') === 'true';
  const { data: conversas } = useSuspenseQuery(consultaDaPagina(parametros));

  const filtrar = (chave: string, valor: string) => {
    const novos = new URLSearchParams(parametros);
    if (valor) novos.set(chave, valor);
    else novos.delete(chave);
    setParametros(novos);
  };

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Mensagens</h1>
          <p className="text-secondary mb-0">
            Suas conversas individuais e os chats das salas de que você participa. O chat de cada
            sala também fica na aba "Chat da sala".
          </p>
        </div>
        <Link to={CAMINHO_NOVA_CONVERSA} className="btn btn-primary">
          Nova conversa
        </Link>
      </div>

      <Card className="shadow-sm">
        <Card.Header className="bg-white d-flex flex-wrap justify-content-between align-items-center gap-2">
          <Nav variant="pills" activeKey={tipo} aria-label="Tipo de conversa">
            {ABAS.map((aba) => (
              <Nav.Item key={aba.valor}>
                <Nav.Link eventKey={aba.valor} onClick={() => filtrar('tipo', aba.valor)}>
                  {aba.rotulo}
                </Nav.Link>
              </Nav.Item>
            ))}
          </Nav>
          <Form.Check
            type="switch"
            id="somente-nao-lidas"
            label="Só com mensagens não lidas"
            checked={naoLidas}
            onChange={(evento) => filtrar('naoLidas', evento.target.checked ? 'true' : '')}
          />
        </Card.Header>
        {conversas.length === 0 ? (
          <Card.Body className="text-secondary">
            Nenhuma conversa por aqui. Use "Nova conversa" para falar com alguém das suas salas.
          </Card.Body>
        ) : (
          <ListaConversas conversas={conversas} />
        )}
      </Card>
    </div>
  );
}

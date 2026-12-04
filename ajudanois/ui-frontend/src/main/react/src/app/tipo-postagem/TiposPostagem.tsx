import { useSuspenseQuery } from '@tanstack/react-query';
import { Card } from 'react-bootstrap';
import { Link } from 'react-router';
import { clienteConsultas } from '../../d5';
import { consultaTipos } from './api';
import { TabelaTipos } from './TabelaTipos';

export const CAMINHO_NOVO_TIPO = '/sala/tipo-postagem/inclusao';

export const loader = () => clienteConsultas.ensureQueryData(consultaTipos());

/**
 * Página da F01 - Gerenciamento de postagens: a lista dos tipos, ativos e desativados (RN007).
 * Cadastro, edição, detalhes e exclusão abrem em páginas próprias.
 */
export function TiposPostagem() {
  const { data: tipos } = useSuspenseQuery(consultaTipos());

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Tipos de postagem</h1>
          <p className="text-secondary mb-0">
            Os tipos dão nome e cor às postagens do mural das salas. Os tipos do sistema podem mudar
            de nome e de cor, mas não podem ser desativados nem excluídos.
          </p>
        </div>
        <Link to={CAMINHO_NOVO_TIPO} className="btn btn-primary">
          Novo tipo de postagem
        </Link>
      </div>

      <Card className="shadow-sm">
        <Card.Body className="p-0">
          {tipos.length === 0 ? (
            <p className="text-secondary p-4 mb-0">Nenhum tipo de postagem encontrado.</p>
          ) : (
            <TabelaTipos tipos={tipos} />
          )}
        </Card.Body>
      </Card>
    </div>
  );
}

import type { ReactNode } from 'react';
import { Breadcrumb } from 'react-bootstrap';
import { Link } from 'react-router';

interface CabecalhoProps {
  titulo: ReactNode;
  descricao?: ReactNode;
  /** Trilha abaixo de "Usuários"; o último item é a página atual. */
  trilha?: { rotulo: string; caminho?: string }[];
  acoes?: ReactNode;
}

/** Trilha de navegação, título e botões principais da página. */
export function CabecalhoPagina({ titulo, descricao, trilha = [], acoes }: CabecalhoProps) {
  return (
    <div className="mb-4">
      {trilha.length > 0 && (
        <Breadcrumb className="small">
          <Breadcrumb.Item linkAs={Link} linkProps={{ to: '/administrativo/usuario/pesquisa' }}>
            Usuários
          </Breadcrumb.Item>
          {trilha.map((item) =>
            item.caminho ? (
              <Breadcrumb.Item key={item.rotulo} linkAs={Link} linkProps={{ to: item.caminho }}>
                {item.rotulo}
              </Breadcrumb.Item>
            ) : (
              <Breadcrumb.Item key={item.rotulo} active>
                {item.rotulo}
              </Breadcrumb.Item>
            ),
          )}
        </Breadcrumb>
      )}
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-2">
        <div>
          <h1 className="h3 mb-1">{titulo}</h1>
          {descricao && <p className="text-secondary mb-0">{descricao}</p>}
        </div>
        {acoes && <div className="d-flex flex-wrap gap-2">{acoes}</div>}
      </div>
    </div>
  );
}

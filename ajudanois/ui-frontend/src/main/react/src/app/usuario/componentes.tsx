import type { ReactNode } from 'react';
import { Badge, Breadcrumb, Button, Modal } from 'react-bootstrap';
import { Link } from 'react-router';
import { NOMES_PAPEIS, type Papel } from '../navegacao';
import { NOMES_SITUACOES, type Situacao } from './api';

/** Partes comuns às páginas da F09. */

const CORES_SITUACOES: Record<Situacao, string> = {
  CONVITE_PENDENTE: 'warning',
  ATIVO: 'success',
  REMOVIDO: 'secondary',
};

export function BadgeSituacao({ situacao }: { situacao: Situacao }) {
  return (
    <Badge
      bg={CORES_SITUACOES[situacao]}
      text={situacao === 'CONVITE_PENDENTE' ? 'dark' : undefined}
    >
      {NOMES_SITUACOES[situacao]}
    </Badge>
  );
}

export function BadgePapel({ papel }: { papel: Papel }) {
  return (
    <Badge bg="light" text="dark" className="border">
      {NOMES_PAPEIS[papel]}
    </Badge>
  );
}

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

interface ConfirmacaoProps {
  aberta: boolean;
  titulo: string;
  mensagem: string;
  rotuloConfirmar: string;
  perigosa?: boolean;
  aoConfirmar: () => void;
  aoCancelar: () => void;
}

/** Confirmação curta "tem certeza?" antes de uma ação. */
export function Confirmacao({
  aberta,
  titulo,
  mensagem,
  rotuloConfirmar,
  perigosa = false,
  aoConfirmar,
  aoCancelar,
}: ConfirmacaoProps) {
  return (
    <Modal show={aberta} onHide={aoCancelar} centered>
      <Modal.Header closeButton>
        <Modal.Title className="h5">{titulo}</Modal.Title>
      </Modal.Header>
      <Modal.Body>{mensagem}</Modal.Body>
      <Modal.Footer>
        <Button variant="outline-secondary" onClick={aoCancelar}>
          Cancelar
        </Button>
        <Button variant={perigosa ? 'danger' : 'primary'} onClick={aoConfirmar}>
          {rotuloConfirmar}
        </Button>
      </Modal.Footer>
    </Modal>
  );
}

export function formatarData(data: string): string {
  return new Date(data).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

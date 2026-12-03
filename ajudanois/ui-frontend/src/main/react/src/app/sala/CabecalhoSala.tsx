import { useQuery } from '@tanstack/react-query';
import { Alert, Spinner } from 'react-bootstrap';
import type { ReactNode } from 'react';
import { mensagemErro } from '../../d5';
import { AbasSala } from './AbasSala';
import { consultaSala, type Pessoa, type Sala } from './api';
import { BadgeSituacao } from './BadgeSituacao';
import { Voltar } from './Voltar';

const nomes = (pessoas: Pessoa[]) => pessoas.map((pessoa) => pessoa.nome).join(', ');

interface Props {
  id: string;
  children: (sala: Sala) => ReactNode;
}

/**
 * Cabeçalho das páginas da sala (F04): nome, matéria, professores e monitores, com as abas da sala
 * logo acima. O conteúdo de cada página vem em `children`, já com a sala carregada.
 */
export function CabecalhoSala({ id, children }: Props) {
  const sala = useQuery(consultaSala(id));
  // Com erro (por exemplo, outra pessoa entrou), não mostra o que estava guardado de antes.
  const dados = sala.isError ? undefined : sala.data;

  return (
    <div>
      <Voltar />
      <AbasSala sala={id} />
      {sala.isPending && <Spinner animation="border" role="status" />}
      {sala.isError && <Alert variant="danger">{mensagemErro(sala.error)}</Alert>}
      {dados && (
        <>
          <div className="mb-4">
            <div className="d-flex flex-wrap align-items-center gap-2 mb-1">
              <h1 className="h3 mb-0">{dados.nome}</h1>
              <BadgeSituacao situacao={dados.situacao} />
            </div>
            <p className="text-secondary mb-1">
              {dados.materiaCodigo} · {dados.materiaNome}
              {dados.materiaArquivada && ' (matéria arquivada)'}
            </p>
            <p className="small mb-0">
              <strong>Professores:</strong> {nomes(dados.professores)}
              <span className="mx-2 text-secondary">|</span>
              <strong>Monitores:</strong> {dados.monitores.length ? nomes(dados.monitores) : 'nenhum ainda'}
            </p>
          </div>
          {dados.situacao === 'ARQUIVADA' && (
            <Alert variant="secondary">
              Sala arquivada: somente para leitura. Não recebe novas postagens, mensagens, entradas de alunos,
              convites nem monitores.
            </Alert>
          )}
          {children(dados)}
        </>
      )}
    </div>
  );
}

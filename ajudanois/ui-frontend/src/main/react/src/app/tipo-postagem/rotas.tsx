import type { RouteObject } from 'react-router';
import { AlteracaoTipo } from './AlteracaoTipo';
import { BuscaTipo } from './BuscaTipo';
import { ExclusaoTipo } from './ExclusaoTipo';
import { InclusaoTipo } from './InclusaoTipo';
import { ListaTipos } from './ListaTipos';
import { TiposPostagem } from './TiposPostagem';

const TODAS = ['editar', 'desativar', 'reativar', 'excluir'] as const;

/** Rotas da F01 - Gerenciamento de postagens: a página da funcionalidade e uma página por parte. */
export const rotasTiposPostagem: RouteObject[] = [
  { path: 'sala/tipo-postagem/pesquisa', element: <TiposPostagem /> },
  { path: 'sala/tipo-postagem/inclusao', element: <InclusaoTipo /> },
  {
    path: 'sala/tipo-postagem/ativos',
    element: (
      <ListaTipos
        titulo="Tipos ativos"
        explicacao="Estes tipos aparecem para quem cria uma postagem."
        pesquisa={{ ativo: true }}
        acoes={[...TODAS]}
      />
    ),
  },
  {
    path: 'sala/tipo-postagem/desativados',
    element: (
      <ListaTipos
        titulo="Tipos desativados"
        explicacao="Estes tipos não aparecem na hora de criar uma postagem, mas as postagens antigas continuam com eles."
        pesquisa={{ ativo: false }}
        acoes={[...TODAS]}
      />
    ),
  },
  {
    path: 'sala/tipo-postagem/todos',
    element: (
      <ListaTipos
        titulo="Todos os tipos"
        explicacao="Tipos ativos e desativados, do sistema e personalizados."
        pesquisa={{}}
        acoes={[...TODAS]}
      />
    ),
  },
  { path: 'sala/tipo-postagem/busca', element: <BuscaTipo /> },
  {
    path: 'sala/tipo-postagem/editar',
    element: (
      <ListaTipos
        titulo="Editar tipo"
        explicacao="Escolha o tipo que quer editar. Os tipos do sistema também podem mudar de nome e de cor."
        pesquisa={{}}
        acoes={['editar']}
      />
    ),
  },
  {
    path: 'sala/tipo-postagem/desativar',
    element: (
      <ListaTipos
        titulo="Desativar tipo"
        explicacao="Escolha o tipo que quer desativar. Os tipos do sistema não podem ser desativados."
        pesquisa={{ ativo: true }}
        acoes={['desativar']}
      />
    ),
  },
  {
    path: 'sala/tipo-postagem/reativar',
    element: (
      <ListaTipos
        titulo="Reativar tipo"
        explicacao="Escolha o tipo desativado que quer reativar."
        pesquisa={{ ativo: false }}
        acoes={['reativar']}
      />
    ),
  },
  {
    path: 'sala/tipo-postagem/excluir',
    element: (
      <ListaTipos
        titulo="Excluir tipo"
        explicacao="Escolha o tipo que quer excluir. Os tipos do sistema não podem ser excluídos."
        pesquisa={{}}
        acoes={['excluir']}
      />
    ),
  },
  { path: 'sala/tipo-postagem/:id/alteracao', element: <AlteracaoTipo /> },
  { path: 'sala/tipo-postagem/:id/exclusao', element: <ExclusaoTipo /> },
];

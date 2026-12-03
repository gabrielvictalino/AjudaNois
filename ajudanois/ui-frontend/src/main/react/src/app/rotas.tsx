import { createBrowserRouter, Navigate, type RouteObject } from 'react-router';
import { exigirAutenticacao, RotaProtegida } from '../d5';
import { ErroRota } from '../d5/bootstrap/ErroRota';
import { App } from './App';
import { EmConstrucao } from './em-construcao/EmConstrucao';
import { paginasEmConstrucao } from './navegacao';
import { rotaPrimeiroAcesso, rotasUsuario } from './usuario/rotas';
import { rotasTiposPostagem } from './tipo-postagem/rotas';
import { rotasMateria } from './materia/rotas';
import { rotasNotificacao } from './notificacao/rotas';
import { rotasHistoricoAcademico } from './historico-academico/rotas';

/**
 * Uma rota por página do menu e das abas da sala (ver `navegacao.ts`). Ao programar uma
 * funcionalidade, coloque as rotas dela antes de `paginasPendentes`: a primeira rota que casa com
 * o caminho é a usada, então a página real substitui a de "em construção".
 */
const paginasPendentes: RouteObject[] = paginasEmConstrucao().map((pagina) => ({
  path: pagina.caminho.slice(1),
  element: <EmConstrucao titulo={pagina.titulo} funcionalidade={pagina.funcionalidade} />,
}));

export const rotas: RouteObject[] = [
  {
    path: '/',
    Component: App,
    // Caminhos que não correspondem a nenhuma rota
    ErrorBoundary: ErroRota,
    children: [
      {
        path: 'login',
        lazy: async () => ({ Component: (await import('./login/Login')).Login }),
      },
      rotaPrimeiroAcesso,
      {
        Component: RotaProtegida,
        // Erros dos loaders das rotas filhas, exibidos dentro do layout, com o menu
        ErrorBoundary: ErroRota,
        loader: exigirAutenticacao,
        children: [
          { index: true, element: <Navigate to="/inicio" replace /> },
          {
            path: 'inicio',
            lazy: async () => ({ Component: (await import('./inicio/Inicio')).Inicio }),
          },
          {
            path: 'administrativo/sala/:id/visualizacao',
            lazy: async () => ({
              Component: (await import('./sala/SalaVisualizacao')).SalaVisualizacao,
            }),
          },
          ...rotasUsuario,
          ...rotasTiposPostagem,
          ...rotasMateria,
          ...rotasNotificacao,
          ...rotasHistoricoAcademico,
          ...paginasPendentes,
        ],
      },
    ],
  },
];

export const roteador = createBrowserRouter(rotas);

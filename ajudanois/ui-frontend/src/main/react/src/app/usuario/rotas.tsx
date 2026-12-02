import type { RouteObject } from 'react-router';

/** Rotas da F09 - Gerenciamento de usuários (dentro do login). */
export const rotasUsuario: RouteObject[] = [
  {
    path: 'administrativo/usuario/pesquisa',
    lazy: async () => ({
      Component: (await import('./UsuarioFuncionalidade')).UsuarioFuncionalidade,
    }),
  },
  {
    path: 'administrativo/usuario/autorizar',
    lazy: async () => ({ Component: (await import('./AutorizarEmails')).AutorizarEmails }),
  },
  {
    path: 'administrativo/usuario/lista',
    lazy: async () => ({ Component: (await import('./ListaUsuarios')).ListaUsuarios }),
  },
  {
    path: 'administrativo/usuario/ver/:email',
    lazy: async () => ({ Component: (await import('./UsuarioDetalhe')).UsuarioDetalhe }),
  },
  {
    path: 'administrativo/usuario/materias/:email',
    lazy: async () => ({ Component: (await import('./MateriasProfessor')).MateriasProfessor }),
  },
  {
    path: 'administrativo/usuario/historico/:email',
    lazy: async () => ({ Component: (await import('./HistoricoUsuario')).HistoricoUsuario }),
  },
];

/** Primeiro acesso pelo link do convite: fica fora do login, como a própria tela de login. */
export const rotaPrimeiroAcesso: RouteObject = {
  path: 'primeiro-acesso',
  lazy: async () => ({ Component: (await import('./PrimeiroAcesso')).PrimeiroAcesso }),
};

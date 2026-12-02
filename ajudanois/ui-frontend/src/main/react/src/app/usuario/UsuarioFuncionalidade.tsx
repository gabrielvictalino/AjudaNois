import { Link } from 'react-router';

/** Botões da página da F09, cada um levando a uma parte da funcionalidade. */
export const PARTES_USUARIO = [
  { rotulo: 'Autorizar e-mails', caminho: '/administrativo/usuario/autorizar' },
  { rotulo: 'Ver todos os usuários', caminho: '/administrativo/usuario/lista' },
  {
    rotulo: 'Buscar por nome, e-mail ou matrícula',
    caminho: '/administrativo/usuario/lista?busca=1',
  },
  {
    rotulo: 'Ver convites pendentes (reenviar ou cancelar)',
    caminho: '/administrativo/usuario/lista?situacao=CONVITE_PENDENTE',
  },
  { rotulo: 'Ver usuários ativos', caminho: '/administrativo/usuario/lista?situacao=ATIVO' },
  { rotulo: 'Ver usuários removidos', caminho: '/administrativo/usuario/lista?situacao=REMOVIDO' },
  {
    rotulo: 'Editar matérias de um professor',
    caminho: '/administrativo/usuario/lista?papel=PROFESSOR',
  },
  { rotulo: 'Ver alunos', caminho: '/administrativo/usuario/lista?papel=ALUNO' },
  { rotulo: 'Ver coordenadores', caminho: '/administrativo/usuario/lista?papel=COORDENADOR' },
  { rotulo: 'Remover um usuário', caminho: '/administrativo/usuario/lista?situacao=ATIVO' },
  { rotulo: 'Ver o histórico de um usuário', caminho: '/administrativo/usuario/lista' },
];

/** Página da F09 - Gerenciamento de usuários: uma lista de botões, um para cada parte. */
export function UsuarioFuncionalidade() {
  return (
    <div>
      <h1 className="h3 mb-1">Usuários</h1>
      <p className="text-secondary mb-4">
        F09 · Gerenciamento de usuários. Só entra na plataforma quem tem o e-mail autorizado pela
        coordenação. O papel definido na autorização não muda depois.
      </p>
      <div className="d-grid gap-2" style={{ maxWidth: '32rem' }}>
        {PARTES_USUARIO.map((parte, indice) => (
          <Link
            key={parte.rotulo}
            to={parte.caminho}
            className={indice === 0 ? 'btn btn-primary' : 'btn btn-outline-primary'}
          >
            {parte.rotulo}
          </Link>
        ))}
      </div>
    </div>
  );
}

export function VoltarUsuarios() {
  return (
    <Link to="/administrativo/usuario/pesquisa" className="btn btn-outline-secondary mt-4">
      Voltar para Usuários
    </Link>
  );
}

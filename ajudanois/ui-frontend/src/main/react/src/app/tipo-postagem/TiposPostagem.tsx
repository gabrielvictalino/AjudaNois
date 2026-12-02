import { Link } from 'react-router';

/** Partes da F01, cada uma com a sua página. */
export const PARTES_TIPOS = [
  { rotulo: 'Criar tipo de postagem', caminho: '/sala/tipo-postagem/inclusao', principal: true },
  { rotulo: 'Ver tipos ativos', caminho: '/sala/tipo-postagem/ativos' },
  { rotulo: 'Ver tipos desativados', caminho: '/sala/tipo-postagem/desativados' },
  { rotulo: 'Ver todos os tipos', caminho: '/sala/tipo-postagem/todos' },
  { rotulo: 'Buscar tipo pelo nome', caminho: '/sala/tipo-postagem/busca' },
  { rotulo: 'Editar nome, cor ou descrição', caminho: '/sala/tipo-postagem/editar' },
  { rotulo: 'Desativar tipo', caminho: '/sala/tipo-postagem/desativar' },
  { rotulo: 'Reativar tipo', caminho: '/sala/tipo-postagem/reativar' },
  { rotulo: 'Excluir tipo', caminho: '/sala/tipo-postagem/excluir' },
];

/** Página da F01 - Gerenciamento de postagens: um botão para cada parte. */
export function TiposPostagem() {
  return (
    <div>
      <h1 className="h3 mb-1">Tipos de postagem</h1>
      <p className="text-secondary mb-4">
        F01 · Os tipos de postagem dão nome e cor às postagens do mural das salas. Aula, Atividade,
        Comunicado, Material didático, Chamada, Avaliação e Extra são do sistema: dá para mudar o
        nome e a cor, mas não desativar nem excluir.
      </p>
      <div className="d-grid gap-2" style={{ maxWidth: '28rem' }}>
        {PARTES_TIPOS.map((parte) => (
          <Link
            key={parte.caminho}
            to={parte.caminho}
            className={parte.principal ? 'btn btn-primary' : 'btn btn-outline-primary'}
          >
            {parte.rotulo}
          </Link>
        ))}
      </div>
      <Link to="/inicio" className="btn btn-outline-secondary mt-4">
        Voltar ao início
      </Link>
    </div>
  );
}

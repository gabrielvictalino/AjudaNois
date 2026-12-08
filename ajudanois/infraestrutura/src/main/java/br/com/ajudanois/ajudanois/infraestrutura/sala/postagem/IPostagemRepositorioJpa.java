package br.com.ajudanois.ajudanois.infraestrutura.sala.postagem;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.sala.postagem.PostagemProjecao;

public interface IPostagemRepositorioJpa extends JpaRepository<PostagemJpa, Long> {
	String PROJECAO = """
			select new br.com.ajudanois.ajudanois.aplicacao.sala.postagem.PostagemProjecao(
			       p.identificador, p.sala.identificador, t.identificador, t.nome, t.cor, t.excluido, p.modelo,
			       p.autor, u.nome, p.titulo, p.publicadaEm, p.editadaEm, p.texto, p.link, p.anexoNome,
			       p.anexoTamanho, p.aulaData, p.aulaHorario, p.aulaLink, p.unidade, p.fixado)
			  from PostagemJpa p
			  join p.tipo t
			  left join UsuarioJpa u on u.email = p.autor
			""";

	/** Quantas postagens usam o tipo (F01, RN006). */
	@Query("select count(p) from PostagemJpa p where p.tipo.identificador = :tipo")
	long contarPorTipo(Long tipo);

	/** Mural da sala (RN013): os fixados vêm primeiro e, depois, os mais recentes. */
	@Query(value = PROJECAO + """
			 where p.sala.identificador = :sala
			   and (:tipo is null or t.identificador = :tipo)
			 order by p.fixado desc, p.publicadaEm desc, p.identificador desc
			""", countQuery = """
			select count(p)
			  from PostagemJpa p
			 where p.sala.identificador = :sala
			   and (:tipo is null or p.tipo.identificador = :tipo)
			""")
	Page<PostagemProjecao> pesquisar(Long sala, @Nullable Long tipo, Pageable pageable);

	@Query(PROJECAO + " where p.identificador = :identificador")
	Optional<PostagemProjecao> buscarProjecao(Long identificador);
}

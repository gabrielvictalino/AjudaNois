package br.com.ajudanois.ajudanois.infraestrutura.sala.tipopostagem;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem.TipoPostagemProjecao;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemSistema;

public interface ITipoPostagemRepositorioJpa extends JpaRepository<TipoPostagemJpa, Long> {
	@Query("""
			select count(t) > 0
			  from TipoPostagemJpa t
			 where t.identificador = :identificador
			   and t.excluido = false
			""")
	boolean existeNaoExcluido(Long identificador);

	/** Considera também os tipos excluídos, cujo nome continua reservado (RN006). */
	@Query("""
			select count(t) > 0
			  from TipoPostagemJpa t
			 where t.nomeNormalizado = :nomeNormalizado
			   and (:identificadorIgnorado is null or t.identificador <> :identificadorIgnorado)
			""")
	boolean existePorNome(String nomeNormalizado, @Nullable Long identificadorIgnorado);

	/** A cor de um tipo excluído fica livre (RN003). */
	@Query("""
			select count(t) > 0
			  from TipoPostagemJpa t
			 where t.cor = :cor
			   and t.excluido = false
			   and (:identificadorIgnorado is null or t.identificador <> :identificadorIgnorado)
			""")
	boolean existePorCor(String cor, @Nullable Long identificadorIgnorado);

	@Query("""
			select count(t) > 0
			  from TipoPostagemJpa t
			 where t.sistema = :sistema
			""")
	boolean existePorSistema(TipoPostagemSistema sistema);

	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.sala.tipopostagem.TipoPostagemProjecao(t.identificador, t.nome, t.cor, t.descricao, t.ativo, t.sistema)
			  from TipoPostagemJpa t
			 where t.excluido = false
			   and (:nome is null or lower(t.nome) like :nome escape '\\')
			   and (:ativo is null or t.ativo = :ativo)
			""")
	Page<TipoPostagemProjecao> pesquisar(@Nullable String nome, @Nullable Boolean ativo, Pageable pageable);
}

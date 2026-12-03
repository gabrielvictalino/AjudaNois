package br.com.ajudanois.ajudanois.infraestrutura.selecao.inscricao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface IArquivoRespostaRepositorioJpa extends JpaRepository<ArquivoRespostaJpa, Long> {
	Optional<ArquivoRespostaJpa> findByInscricaoAndPergunta(Long inscricao, int pergunta);

	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("delete from ArquivoRespostaJpa a where a.inscricao = :inscricao")
	void excluirDaInscricao(Long inscricao);
}

package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.mensagem;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.LeituraProjecao;
import br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.MensagemProjecao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.mensagem.SituacaoMensagem;

public interface IMensagemRepositorioJpa extends JpaRepository<MensagemJpa, Long> {
	String PROJECAO = """
			select new br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.MensagemProjecao(
			       m.identificador, m.autor, m.texto, m.anexoNome, m.anexoTipo, m.anexoTamanho,
			       r.identificador, m.enviadaEm, m.editadaEm, m.situacao)
			  from MensagemJpa m
			  left join m.respostaA r
			 where m.conversa.identificador = :conversa
			""";

	/** RN009 e RN010. */
	@Query("""
			select m.identificador
			  from MensagemJpa m
			 where m.conversa.identificador = :conversa
			   and m.situacao = :visivel
			   and m.autor <> :leitor
			   and not exists (select l from MensagemJpa lida join lida.leituras l
			                    where lida = m and l.leitor = :leitor)
			 order by m.enviadaEm, m.identificador
			""")
	List<Long> naoLidas(Long conversa, String leitor, SituacaoMensagem visivel);

	/** RN015. */
	@Query(PROJECAO + " order by m.enviadaEm, m.identificador")
	List<MensagemProjecao> daConversa(Long conversa);

	@Query(value = PROJECAO, countQuery = "select count(m) from MensagemJpa m where m.conversa.identificador = :conversa")
	Page<MensagemProjecao> pesquisar(Long conversa, Pageable pageable);

	@Query("""
			select new br.com.ajudanois.ajudanois.aplicacao.comunicacao.mensagem.LeituraProjecao(
			       m.identificador, l.leitor, l.lidaEm)
			  from MensagemJpa m
			  join m.leituras l
			 where m.conversa.identificador = :conversa
			 order by l.lidaEm
			""")
	List<LeituraProjecao> leiturasDaConversa(Long conversa);
}

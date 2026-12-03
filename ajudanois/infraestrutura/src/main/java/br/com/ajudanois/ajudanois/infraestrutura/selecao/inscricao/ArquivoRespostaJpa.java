package br.com.ajudanois.ajudanois.infraestrutura.selecao.inscricao;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.ArquivoResposta;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * PDF enviado numa resposta da inscrição (F03, RN011). Fica numa tabela própria, fora do agregado
 * carregado a cada busca, e só é lido quando alguém baixa o arquivo.
 */
@Entity
@Table(name = "IAR_ARQUIVO", uniqueConstraints = @UniqueConstraint(columnNames = { "INS_ID", "IAR_PERGUNTA" }))
public class ArquivoRespostaJpa {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "IAR_ID", updatable = false)
	private @Nullable Long identificador;

	/** Identificador da inscrição (INS_INSCRICAO.INS_ID). */
	@Column(name = "INS_ID", updatable = false)
	@NotNull
	private Long inscricao;

	@Column(name = "IAR_PERGUNTA", updatable = false)
	private int pergunta;

	@Column(name = "IAR_NOME", updatable = false)
	@NotNull
	@Size(max = ArquivoResposta.NOME_TAMANHO)
	private String nome;

	@Lob
	@Basic(fetch = FetchType.LAZY)
	@Column(name = "IAR_CONTEUDO", updatable = false, length = (int) ArquivoResposta.TAMANHO_MAXIMO)
	@NotNull
	private byte[] conteudo;

	protected ArquivoRespostaJpa() {
	}

	public ArquivoRespostaJpa(Long inscricao, int pergunta, String nome, byte[] conteudo) {
		this.inscricao = inscricao;
		this.pergunta = pergunta;
		this.nome = nome;
		this.conteudo = conteudo.clone();
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public Long getInscricao() {
		return inscricao;
	}

	public int getPergunta() {
		return pergunta;
	}

	public String getNome() {
		return nome;
	}

	public byte[] getConteudo() {
		return conteudo.clone();
	}
}

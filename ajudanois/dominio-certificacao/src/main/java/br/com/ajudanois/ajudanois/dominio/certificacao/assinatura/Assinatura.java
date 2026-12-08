package br.com.ajudanois.ajudanois.dominio.certificacao.assinatura;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/** Assinatura dos certificados (RN001), única no sistema e cadastrada pela coordenação, com o cargo fixo. */
public final class Assinatura implements IAgregado<AssinaturaIdentificador> {
	public static final int NOME_TAMANHO = 100;
	public static final int CARGO_TAMANHO = 100;
	/** RN001: quem assina é sempre o coordenador. */
	public static final String CARGO = "Coordenador";

	public static final String NOME_EM_BRANCO = "Informe o nome de quem assina";
	public static final String NOME_LONGO = "O nome de quem assina tem no máximo " + NOME_TAMANHO + " caracteres";
	public static final String CARGO_EM_BRANCO = "Informe o cargo de quem assina";
	public static final String SEM_IMAGEM = "A assinatura não tem imagem";

	private final Optional<AssinaturaIdentificador> identificador;
	private final String nome;
	private final Optional<ImagemAssinatura> imagem;

	public Assinatura(Optional<AssinaturaIdentificador> identificador, String nome,
			Optional<ImagemAssinatura> imagem) {
		this.identificador = Objects.requireNonNull(identificador);
		this.nome = Validate.notBlank(nome, NOME_EM_BRANCO).strip();
		Validate.isTrue(this.nome.length() <= NOME_TAMANHO, NOME_LONGO);
		this.imagem = Objects.requireNonNull(imagem);
	}

	/** RN002: o certificado aprovado ou reemitido guarda uma cópia da assinatura de agora. */
	public CopiaAssinatura copiar() {
		return new CopiaAssinatura(nome, CARGO, imagem);
	}

	/** RN002: a coordenação pode remover só a imagem; o certificado passa a mostrar o nome escrito. */
	public Assinatura removerImagem() {
		Validate.validState(imagem.isPresent(), SEM_IMAGEM);
		return new Assinatura(identificador, nome, Optional.empty());
	}

	@Override
	public Optional<AssinaturaIdentificador> getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public String getCargo() {
		return CARGO;
	}

	public Optional<ImagemAssinatura> getImagem() {
		return imagem;
	}
}

package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * E-mail de aviso (F02, F04, F08 e F09), gravado no histórico de envios. Traz o que aconteceu e o link que
 * leva direto ao item no sistema (R004).
 */
public final class Notificacao implements IAgregado<NotificacaoIdentificador> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe e-mail com o identificador %s";
	public static final int ASSUNTO_TAMANHO = 200;
	public static final int TEXTO_TAMANHO = 4000;
	public static final int LINK_TAMANHO = 500;
	public static final String ASSUNTO_EM_BRANCO = "Informe o assunto do e-mail";
	public static final String TEXTO_EM_BRANCO = "Informe o texto do e-mail";
	public static final String LINK_INVALIDO = "O link do e-mail deve ser um caminho do site, começando com /";

	private final Optional<NotificacaoIdentificador> identificador;
	private final Email destinatario;
	private final String assunto;
	private final String texto;
	private final String link;
	private final LocalDateTime enviadaEm;

	public Notificacao(Optional<NotificacaoIdentificador> identificador, Email destinatario, String assunto,
			String texto, String link, LocalDateTime enviadaEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.destinatario = Objects.requireNonNull(destinatario);
		this.assunto = Validate.notBlank(assunto, ASSUNTO_EM_BRANCO).strip();
		Validate.isTrue(this.assunto.length() <= ASSUNTO_TAMANHO, "O assunto tem no máximo %d caracteres",
				ASSUNTO_TAMANHO);
		this.texto = Validate.notBlank(texto, TEXTO_EM_BRANCO).strip();
		Validate.isTrue(this.texto.length() <= TEXTO_TAMANHO, "O texto tem no máximo %d caracteres", TEXTO_TAMANHO);
		this.link = Objects.requireNonNull(link).strip();
		Validate.isTrue(this.link.startsWith("/") && this.link.length() <= LINK_TAMANHO, LINK_INVALIDO);
		this.enviadaEm = Objects.requireNonNull(enviadaEm);
	}

	/** E-mail novo, ainda sem identificador, para o notificador enviar. */
	public static Notificacao nova(Email destinatario, String assunto, String texto, String link,
			LocalDateTime enviadaEm) {
		return new Notificacao(Optional.empty(), destinatario, assunto, texto, link, enviadaEm);
	}

	@Override
	public Optional<NotificacaoIdentificador> getIdentificador() {
		return identificador;
	}

	public Email getDestinatario() {
		return destinatario;
	}

	public String getAssunto() {
		return assunto;
	}

	public String getTexto() {
		return texto;
	}

	public String getLink() {
		return link;
	}

	public LocalDateTime getEnviadaEm() {
		return enviadaEm;
	}
}

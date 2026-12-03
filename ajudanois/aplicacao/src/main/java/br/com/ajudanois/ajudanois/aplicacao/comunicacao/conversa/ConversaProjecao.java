package br.com.ajudanois.ajudanois.aplicacao.comunicacao.conversa;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.Pessoa;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.Conversa;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.ConversaIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.conversa.TipoConversa;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/** Linha da lista de Mensagens: com quem é a conversa, quantas não lidas (RN010) e a última mensagem. */
public final class ConversaProjecao implements IProjecao<Conversa> {
	private final ConversaIdentificador identificador;
	private final TipoConversa tipo;
	private final Optional<SalaIdentificador> sala;
	private final Optional<String> salaNome;
	private final Optional<Pessoa> outraPessoa;
	private final long naoLidas;
	private final Optional<LocalDateTime> ultimaMensagemEm;

	public ConversaProjecao(Long identificador, TipoConversa tipo, @Nullable Long sala, @Nullable String salaNome,
			@Nullable String outraPessoaEmail, @Nullable String outraPessoaNome, Long naoLidas,
			@Nullable LocalDateTime ultimaMensagemEm) {
		this.identificador = new ConversaIdentificador(Objects.requireNonNull(identificador).toString());
		this.tipo = Objects.requireNonNull(tipo);
		this.sala = Optional.ofNullable(sala).map(valor -> new SalaIdentificador(valor.toString()));
		this.salaNome = Optional.ofNullable(salaNome);
		this.outraPessoa = Optional.ofNullable(outraPessoaEmail)
				.map(email -> new Pessoa(email, outraPessoaNome == null ? email : outraPessoaNome));
		this.naoLidas = Objects.requireNonNull(naoLidas);
		this.ultimaMensagemEm = Optional.ofNullable(ultimaMensagemEm);
	}

	public ConversaIdentificador getIdentificador() {
		return identificador;
	}

	public TipoConversa getTipo() {
		return tipo;
	}

	public Optional<SalaIdentificador> getSala() {
		return sala;
	}

	public Optional<String> getSalaNome() {
		return salaNome;
	}

	public Optional<Pessoa> getOutraPessoa() {
		return outraPessoa;
	}

	public long getNaoLidas() {
		return naoLidas;
	}

	public Optional<LocalDateTime> getUltimaMensagemEm() {
		return ultimaMensagemEm;
	}
}

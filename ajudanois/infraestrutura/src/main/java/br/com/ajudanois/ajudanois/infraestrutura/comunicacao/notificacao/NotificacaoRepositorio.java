package br.com.ajudanois.ajudanois.infraestrutura.comunicacao.notificacao;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.Notificacao;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificacaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.NotificacaoServico;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificacaoRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class NotificacaoRepositorio
		extends AgregadoRepositorioAbstrato<NotificacaoIdentificador, Notificacao, Long, NotificacaoJpa>
		implements INotificacaoRepositorio {
	public NotificacaoRepositorio(INotificacaoRepositorioJpa repositorioJpa) {
		super(repositorioJpa, NotificacaoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
	}

	private static Optional<Long> converter(NotificacaoIdentificador identificador) {
		try {
			return Optional.of(Long.valueOf(identificador.toString()));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	protected NotificacaoJpa paraJpa(Notificacao agregado) {
		Objects.requireNonNull(agregado);
		var identificador = agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null);
		return new NotificacaoJpa(identificador, agregado.getDestinatario().toString(), agregado.getAssunto(),
				agregado.getTexto(), agregado.getLink(), agregado.getEnviadaEm());
	}

	@Override
	protected Notificacao paraAgregado(NotificacaoJpa jpa) {
		Objects.requireNonNull(jpa);
		var identificador = new NotificacaoIdentificador(Objects.requireNonNull(jpa.getIdentificador()).toString());
		return new Notificacao(Optional.of(identificador), new Email(jpa.getDestinatario()), jpa.getAssunto(),
				jpa.getTexto(), jpa.getLink(), jpa.getEnviadaEm());
	}

	@Override
	protected Long paraIdentificadorJpa(NotificacaoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).orElseThrow(() -> new AgregadoInexistenteExcecao(
				NotificacaoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorIdentificador(NotificacaoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador).isPresent() && super.existePorIdentificador(identificador);
	}
}

package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Caixa de saída simulada do EX01. Só a coordenação vê os e-mails enviados; ninguém os inclui,
 * altera ou exclui pela tela: eles entram pelo notificador, quando uma funcionalidade publica um
 * evento que pede e-mail.
 */
public final class NotificacaoServico
		extends AgregadoServicoAbstrato<NotificacaoIdentificador, Notificacao, NotificacaoAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe e-mail com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um e-mail com o identificador %s";

	private final IPublicadorEventos publicador;

	public NotificacaoServico(ISegurancaServico segurancaServico, INotificacaoRepositorio repositorio,
			IPublicadorEventos publicador) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.publicador = Objects.requireNonNull(publicador);
	}

	@Override
	public NotificacaoAutorizacoes criarAutorizacoes(Optional<NotificacaoIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var coordenador = getSegurancaServico().possuiAutorizacao(Autorizacao.COORDENADOR.name());
		return new NotificacaoAutorizacoes(coordenador, coordenador);
	}

	/**
	 * Publica um e-mail de teste para a própria coordenação, para conferir o caminho completo:
	 * evento, ouvinte, aceite, decoradores e caixa de saída.
	 */
	public void enviarTeste() {
		validarAutorizacao(Optional.empty(), NotificacaoAutorizacoes::getEnviarTeste);
		publicador.publicar(new EmailTesteSolicitado(new Email(getSegurancaServico().getUsuario())));
	}
}

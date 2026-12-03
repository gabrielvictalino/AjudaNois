package br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.time.LocalDateTime;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.IAceiteNotificacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.comunicacao.notificacao.spi.INotificadorEmail;
import br.com.ajudanois.ajudanois.dominio.evento.IEventoComEmail;
import br.com.ajudanois.ajudanois.dominio.evento.IOuvinteEvento;

/**
 * Ouvinte (padrão Observer) de todos os eventos que pedem e-mail (EX01, R003). Para cada
 * destinatário, monta o e-mail com o que aconteceu e o link do item (R004) e o entrega ao
 * notificador. Quando o evento exige aceite, só recebem os usuários ativos que aceitaram receber
 * notificações (R001 e R002); convites e redefinição de senha não exigem (R005).
 */
public final class OuvinteEventoEmail implements IOuvinteEvento<IEventoComEmail> {
	private static final Logger REGISTRO = System.getLogger(OuvinteEventoEmail.class.getName());

	private final INotificadorEmail notificador;
	private final IAceiteNotificacaoRepositorio aceites;
	private final IUsuarioRepositorio usuarios;

	public OuvinteEventoEmail(INotificadorEmail notificador, IAceiteNotificacaoRepositorio aceites,
			IUsuarioRepositorio usuarios) {
		this.notificador = Objects.requireNonNull(notificador);
		this.aceites = Objects.requireNonNull(aceites);
		this.usuarios = Objects.requireNonNull(usuarios);
	}

	@Override
	public Class<IEventoComEmail> getTipoEvento() {
		return IEventoComEmail.class;
	}

	@Override
	public void receber(IEventoComEmail evento) {
		Objects.requireNonNull(evento);
		for (var destinatario : evento.getDestinatarios()) {
			if (evento.isExigeAceite() && !podeReceber(destinatario)) {
				continue;
			}
			var notificacao = Notificacao.nova(destinatario, evento.getAssunto(), evento.getTexto(),
					evento.getLink(), LocalDateTime.now());
			try {
				notificador.enviar(notificacao);
			} catch (RuntimeException falha) {
				// A falha no e-mail não desfaz a ação de quem publicou o evento; o decorador de
				// registro já guardou a falha no log.
				REGISTRO.log(Level.WARNING, "E-mail não enviado para {0}", destinatario);
			}
		}
	}

	/** R002: usuário ativo que aceitou receber notificações. */
	public boolean podeReceber(Email destinatario) {
		Objects.requireNonNull(destinatario);
		return usuarios.existePorIdentificador(destinatario)
				&& usuarios.buscarPorIdentificador(destinatario).getSituacao() == SituacaoUsuario.ATIVO
				&& aceites.buscarAceite(destinatario).isPresent();
	}
}

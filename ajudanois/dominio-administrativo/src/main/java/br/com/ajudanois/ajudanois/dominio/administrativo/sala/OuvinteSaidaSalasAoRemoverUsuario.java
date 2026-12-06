package br.com.ajudanois.ajudanois.dominio.administrativo.sala;

import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioRemovido;
import br.com.ajudanois.ajudanois.dominio.evento.IOuvinteEvento;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.spi.ISalaRepositorio;

/**
 * Observer da remoção de usuário (F09, RN006): quando um usuário perde o acesso à plataforma, ele
 * sai de todas as salas em que participava, mantendo o histórico nas demais funcionalidades.
 */
public final class OuvinteSaidaSalasAoRemoverUsuario implements IOuvinteEvento<UsuarioRemovido> {
	private final ISalaRepositorio salas;

	public OuvinteSaidaSalasAoRemoverUsuario(ISalaRepositorio salas) {
		this.salas = Objects.requireNonNull(salas);
	}

	@Override
	public Class<UsuarioRemovido> getTipoEvento() {
		return UsuarioRemovido.class;
	}

	@Override
	public void receber(UsuarioRemovido evento) {
		Objects.requireNonNull(evento);
		for (var sala : salas.participadasPor(evento.email())) {
			var atualizada = sala.retirarParticipante(evento.email());
			if (atualizada != sala) {
				salas.alterar(atualizada);
			}
		}
	}
}

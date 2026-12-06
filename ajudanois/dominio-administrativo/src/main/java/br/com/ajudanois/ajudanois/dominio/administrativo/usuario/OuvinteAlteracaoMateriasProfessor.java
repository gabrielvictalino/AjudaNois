package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

import java.time.LocalDateTime;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.administrativo.materia.ProfessoresMateriaAlterados;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;
import br.com.ajudanois.ajudanois.dominio.evento.IOuvinteEvento;

/**
 * Observer de mudanças de professores na matéria (F10, RN011): registra no histórico do usuário
 * (F09, RN010) quando ele passa a lecionar ou deixa de lecionar uma matéria pela tela de matérias.
 */
public final class OuvinteAlteracaoMateriasProfessor implements IOuvinteEvento<ProfessoresMateriaAlterados> {
	private final IUsuarioRepositorio usuarios;

	public OuvinteAlteracaoMateriasProfessor(IUsuarioRepositorio usuarios) {
		this.usuarios = Objects.requireNonNull(usuarios);
	}

	@Override
	public Class<ProfessoresMateriaAlterados> getTipoEvento() {
		return ProfessoresMateriaAlterados.class;
	}

	@Override
	public void receber(ProfessoresMateriaAlterados evento) {
		Objects.requireNonNull(evento);
		var agora = LocalDateTime.now();
		for (var email : evento.adicionados()) {
			if (usuarios.existePorIdentificador(email)) {
				var usuario = usuarios.buscarPorIdentificador(email);
				usuarios.alterar(usuario.registrarAlteracao(
						new AlteracaoUsuario(agora, "Alocado na matéria " + evento.codigo(), evento.responsavel())));
			}
		}
		for (var email : evento.removidos()) {
			if (usuarios.existePorIdentificador(email)) {
				var usuario = usuarios.buscarPorIdentificador(email);
				usuarios.alterar(usuario.registrarAlteracao(
						new AlteracaoUsuario(agora, "Retirado da matéria " + evento.codigo(), evento.responsavel())));
			}
		}
	}
}

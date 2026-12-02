package br.com.ajudanois.ajudanois.infraestrutura.administrativo.usuario;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.AlteracaoUsuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.Convite;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.Usuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.UsuarioServico;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.spi.IUsuarioRepositorio;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class UsuarioRepositorio extends AgregadoRepositorioAbstrato<Email, Usuario, String, UsuarioJpa>
		implements IUsuarioRepositorio {
	private final IUsuarioRepositorioJpa repositorioJpa;

	public UsuarioRepositorio(IUsuarioRepositorioJpa repositorioJpa) {
		super(repositorioJpa, UsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	@Override
	protected UsuarioJpa paraJpa(Usuario agregado) {
		Objects.requireNonNull(agregado);

		var email = agregado.getEmail().toString();
		// A senha não está no agregado: a gravação mantém a que já estava guardada.
		var senha = repositorioJpa.findById(email).map(UsuarioJpa::getSenha).orElse(null);
		var convite = agregado.getConvite();
		var historico = agregado.getHistorico().stream()
				.map(alteracao -> new AlteracaoUsuarioJpa(alteracao.data(), alteracao.descricao(),
						alteracao.responsavel()))
				.toList();
		return new UsuarioJpa(email, agregado.getPapel(), agregado.getSituacao(), agregado.getNome().orElse(null),
				agregado.getMatricula().orElse(null), senha, convite.map(Convite::codigo).orElse(null),
				convite.map(Convite::validade).orElse(null), agregado.getMaterias(), historico);
	}

	@Override
	protected Usuario paraAgregado(UsuarioJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);

		var codigo = agregadoJpa.getConviteCodigo();
		var validade = agregadoJpa.getConviteValidade();
		var convite = codigo != null && validade != null ? Optional.of(new Convite(codigo, validade))
				: Optional.<Convite>empty();
		var historico = agregadoJpa.getHistorico().stream()
				.map(alteracao -> new AlteracaoUsuario(alteracao.getData(), alteracao.getDescricao(),
						alteracao.getResponsavel()))
				.toList();
		return new Usuario(new Email(agregadoJpa.getEmail()), agregadoJpa.getPapel(), agregadoJpa.getSituacao(),
				Optional.ofNullable(agregadoJpa.getNome()), Optional.ofNullable(agregadoJpa.getMatricula()),
				agregadoJpa.getMaterias(), convite, historico);
	}

	@Override
	protected String paraIdentificadorJpa(Email identificador) {
		Objects.requireNonNull(identificador);

		return identificador.toString();
	}

	@Override
	public long contarCoordenadoresAtivos() {
		return repositorioJpa.contar(Autorizacao.COORDENADOR, SituacaoUsuario.ATIVO);
	}

	@Override
	public boolean existeOutroProfessor(String materia, Email ignorado) {
		Objects.requireNonNull(materia);
		Objects.requireNonNull(ignorado);

		return repositorioJpa.existeOutroComMateria(materia, SituacaoUsuario.REMOVIDO, ignorado.toString());
	}

	@Override
	public boolean existePorMatricula(String matricula, Email ignorado) {
		Objects.requireNonNull(matricula);
		Objects.requireNonNull(ignorado);

		return repositorioJpa.existePorMatricula(matricula, ignorado.toString());
	}

	@Override
	public void definirSenha(Email email, String senhaCodificada) {
		Objects.requireNonNull(email);
		Objects.requireNonNull(senhaCodificada);

		var usuario = repositorioJpa.findById(email.toString()).orElseThrow();
		usuario.setSenha(senhaCodificada);
		repositorioJpa.save(usuario);
	}

	@Override
	public Optional<String> buscarSenhaCodificada(Email email) {
		Objects.requireNonNull(email);

		return repositorioJpa.findById(email.toString()).map(UsuarioJpa::getSenha);
	}
}

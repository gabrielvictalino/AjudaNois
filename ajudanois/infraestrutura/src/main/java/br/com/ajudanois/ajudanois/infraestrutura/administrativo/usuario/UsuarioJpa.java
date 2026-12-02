package br.com.ajudanois.ajudanois.infraestrutura.administrativo.usuario;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.SituacaoUsuario;
import br.com.ajudanois.ajudanois.dominio.administrativo.usuario.Usuario;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "USU_USUARIO")
public class UsuarioJpa implements IAgregadoJpa<Usuario> {
	@Id
	@Column(name = "USU_EMAIL", updatable = false)
	@NotNull
	@Size(max = Email.TAMANHO)
	private String email;

	@Enumerated(EnumType.STRING)
	@Column(name = "USU_PAPEL", updatable = false)
	@NotNull
	private Autorizacao papel;

	@Enumerated(EnumType.STRING)
	@Column(name = "USU_SITUACAO")
	@NotNull
	private SituacaoUsuario situacao;

	@Column(name = "USU_NM")
	@Size(max = 150)
	private @Nullable String nome;

	@Column(name = "USU_MATRICULA", unique = true)
	@Size(max = 30)
	private @Nullable String matricula;

	@Column(name = "USU_SENHA")
	@Size(max = 200)
	private @Nullable String senha;

	@Column(name = "USU_CONVITE_CD")
	@Size(max = 64)
	private @Nullable String conviteCodigo;

	@Column(name = "USU_CONVITE_VALIDADE")
	private @Nullable LocalDate conviteValidade;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "USU_MATERIA", joinColumns = @JoinColumn(name = "USU_EMAIL"))
	@OrderColumn(name = "MAT_ORDEM")
	@Column(name = "MAT_ID")
	private List<String> materias = new ArrayList<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "USU_HISTORICO", joinColumns = @JoinColumn(name = "USU_EMAIL"))
	@OrderColumn(name = "HIS_ORDEM")
	private List<AlteracaoUsuarioJpa> historico = new ArrayList<>();

	protected UsuarioJpa() {
	}

	public UsuarioJpa(String email, Autorizacao papel, SituacaoUsuario situacao, @Nullable String nome,
			@Nullable String matricula, @Nullable String senha, @Nullable String conviteCodigo,
			@Nullable LocalDate conviteValidade, List<String> materias, List<AlteracaoUsuarioJpa> historico) {
		this.email = email;
		this.papel = papel;
		this.situacao = situacao;
		this.nome = nome;
		this.matricula = matricula;
		this.senha = senha;
		this.conviteCodigo = conviteCodigo;
		this.conviteValidade = conviteValidade;
		this.materias = new ArrayList<>(materias);
		this.historico = new ArrayList<>(historico);
	}

	public String getEmail() {
		return email;
	}

	public Autorizacao getPapel() {
		return papel;
	}

	public SituacaoUsuario getSituacao() {
		return situacao;
	}

	public @Nullable String getNome() {
		return nome;
	}

	public @Nullable String getMatricula() {
		return matricula;
	}

	public @Nullable String getSenha() {
		return senha;
	}

	public void setSenha(String senha) {
		this.senha = senha;
	}

	public @Nullable String getConviteCodigo() {
		return conviteCodigo;
	}

	public @Nullable LocalDate getConviteValidade() {
		return conviteValidade;
	}

	public List<String> getMaterias() {
		return materias;
	}

	public List<AlteracaoUsuarioJpa> getHistorico() {
		return historico;
	}
}

package br.com.ajudanois.ajudanois.aplicacao.sala.postagem;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.sala.postagem.Postagem;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.Cor;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemSistema;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

/**
 * Postagem como aparece no mural (RN013): a etiqueta com o nome e a cor atuais do tipo, ou os
 * últimos, se o tipo foi excluído (F01, RN006 e RN008), os dados do tipo e, no comunicado, as
 * leituras e se quem está logado já leu. O conteúdo do anexo não vem: é baixado à parte.
 */
public final class PostagemProjecao implements IProjecao<Postagem> {
	private final PostagemIdentificador identificador;
	private final String sala;
	private final String tipo;
	private final String tipoNome;
	private final Cor tipoCor;
	private final boolean tipoExcluido;
	private final TipoPostagemSistema modelo;
	private final String autor;
	private final String autorNome;
	private final String titulo;
	private final LocalDateTime publicadaEm;
	private final Optional<LocalDateTime> editadaEm;
	private final Optional<String> texto;
	private final Optional<String> link;
	private final Optional<String> anexoNome;
	private final Optional<Long> anexoTamanho;
	private final Optional<LocalDate> aulaData;
	private final Optional<LocalTime> aulaHorario;
	private final Optional<String> aulaLink;
	private final Optional<String> unidade;
	private final boolean urgente;
	private final boolean fixado;
	private final int destinatarios;
	private final int leituras;
	private final boolean lidoPorMim;

	public PostagemProjecao(PostagemIdentificador identificador, String sala, String tipo, String tipoNome,
			Cor tipoCor, boolean tipoExcluido, TipoPostagemSistema modelo, String autor, String autorNome,
			String titulo, LocalDateTime publicadaEm, Optional<LocalDateTime> editadaEm, Optional<String> texto,
			Optional<String> link, Optional<String> anexoNome, Optional<Long> anexoTamanho,
			Optional<LocalDate> aulaData, Optional<LocalTime> aulaHorario, Optional<String> aulaLink,
			Optional<String> unidade, boolean urgente, boolean fixado, int destinatarios, int leituras,
			boolean lidoPorMim) {
		this.identificador = Objects.requireNonNull(identificador);
		this.sala = Objects.requireNonNull(sala);
		this.tipo = Objects.requireNonNull(tipo);
		this.tipoNome = Objects.requireNonNull(tipoNome);
		this.tipoCor = Objects.requireNonNull(tipoCor);
		this.tipoExcluido = tipoExcluido;
		this.modelo = Objects.requireNonNull(modelo);
		this.autor = Objects.requireNonNull(autor);
		this.autorNome = Objects.requireNonNull(autorNome);
		this.titulo = Objects.requireNonNull(titulo);
		this.publicadaEm = Objects.requireNonNull(publicadaEm);
		this.editadaEm = Objects.requireNonNull(editadaEm);
		this.texto = Objects.requireNonNull(texto);
		this.link = Objects.requireNonNull(link);
		this.anexoNome = Objects.requireNonNull(anexoNome);
		this.anexoTamanho = Objects.requireNonNull(anexoTamanho);
		this.aulaData = Objects.requireNonNull(aulaData);
		this.aulaHorario = Objects.requireNonNull(aulaHorario);
		this.aulaLink = Objects.requireNonNull(aulaLink);
		this.unidade = Objects.requireNonNull(unidade);
		this.urgente = urgente;
		this.fixado = fixado;
		this.destinatarios = destinatarios;
		this.leituras = leituras;
		this.lidoPorMim = lidoPorMim;
	}

	/** Construtor da consulta JPQL, com os tipos das colunas. */
	public PostagemProjecao(Long identificador, Long sala, Long tipo, String tipoNome, String tipoCor,
			Boolean tipoExcluido, TipoPostagemSistema modelo, String autor, @Nullable String autorNome, String titulo,
			LocalDateTime publicadaEm, @Nullable LocalDateTime editadaEm, @Nullable String texto,
			@Nullable String link, @Nullable String anexoNome, @Nullable Long anexoTamanho,
			@Nullable LocalDate aulaData, @Nullable LocalTime aulaHorario, @Nullable String aulaLink,
			@Nullable String unidade, Boolean urgente, Boolean fixado, Integer destinatarios, Integer leituras,
			Boolean lidoPorMim) {
		this(new PostagemIdentificador(identificador.toString()), sala.toString(), tipo.toString(), tipoNome,
				new Cor(tipoCor), tipoExcluido, modelo, autor, autorNome == null ? autor : autorNome, titulo,
				publicadaEm, Optional.ofNullable(editadaEm), Optional.ofNullable(texto), Optional.ofNullable(link),
				Optional.ofNullable(anexoNome), Optional.ofNullable(anexoTamanho), Optional.ofNullable(aulaData),
				Optional.ofNullable(aulaHorario), Optional.ofNullable(aulaLink), Optional.ofNullable(unidade),
				urgente, fixado, destinatarios, leituras, lidoPorMim);
	}

	public PostagemIdentificador getIdentificador() {
		return identificador;
	}

	public String getSala() {
		return sala;
	}

	public String getTipo() {
		return tipo;
	}

	public String getTipoNome() {
		return tipoNome;
	}

	public Cor getTipoCor() {
		return tipoCor;
	}

	/** Cor do texto da etiqueta, pelo contraste (F01, RN004). */
	public String getTipoCorTexto() {
		return tipoCor.corDoTexto();
	}

	public boolean isTipoExcluido() {
		return tipoExcluido;
	}

	public TipoPostagemSistema getModelo() {
		return modelo;
	}

	public String getAutor() {
		return autor;
	}

	public String getAutorNome() {
		return autorNome;
	}

	public String getTitulo() {
		return titulo;
	}

	public LocalDateTime getPublicadaEm() {
		return publicadaEm;
	}

	public Optional<LocalDateTime> getEditadaEm() {
		return editadaEm;
	}

	public Optional<String> getTexto() {
		return texto;
	}

	public Optional<String> getLink() {
		return link;
	}

	public Optional<String> getAnexoNome() {
		return anexoNome;
	}

	public Optional<Long> getAnexoTamanho() {
		return anexoTamanho;
	}

	public Optional<LocalDate> getAulaData() {
		return aulaData;
	}

	public Optional<LocalTime> getAulaHorario() {
		return aulaHorario;
	}

	public Optional<String> getAulaLink() {
		return aulaLink;
	}

	public Optional<String> getUnidade() {
		return unidade;
	}

	public boolean isUrgente() {
		return urgente;
	}

	public boolean isFixado() {
		return fixado;
	}

	/** Quantos alunos foram escolhidos; zero quando o comunicado é para a sala toda. */
	public int getDestinatarios() {
		return destinatarios;
	}

	public int getLeituras() {
		return leituras;
	}

	public boolean isLidoPorMim() {
		return lidoPorMim;
	}
}

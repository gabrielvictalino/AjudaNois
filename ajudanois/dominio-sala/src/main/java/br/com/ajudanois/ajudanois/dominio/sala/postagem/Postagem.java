package br.com.ajudanois.ajudanois.dominio.sala.postagem;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.TipoPostagemSistema;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Postagem do mural de uma sala (F06). O {@link #getModelo() modelo} diz quais campos a postagem
 * tem: é o tipo do sistema do tipo escolhido ou, nos tipos personalizados, {@code EXTRA} (RN002). A
 * postagem guarda só os identificadores da sala e do tipo, de modo que a etiqueta mostra sempre o
 * nome e a cor atuais do tipo (F01, RN008).
 */
public final class Postagem implements IAgregado<PostagemIdentificador> {
	public static final int TITULO_TAMANHO = 120;
	public static final int TEXTO_TAMANHO = 5000;
	public static final int UNIDADE_TAMANHO = 120;

	public static final String FALTAM_CAMPOS = "Preencha os campos obrigatórios: ";
	public static final String CAMPOS_INDEVIDOS = "Este tipo de postagem não tem os campos: ";
	public static final String TITULO_LONGO = "O título tem no máximo " + TITULO_TAMANHO + " caracteres";
	public static final String TEXTO_LONGO = "O texto tem no máximo " + TEXTO_TAMANHO + " caracteres";
	public static final String UNIDADE_LONGA = "A unidade ou assunto tem no máximo " + UNIDADE_TAMANHO
			+ " caracteres";
	public static final String MATERIAL_SEM_ARQUIVO_NEM_LINK = "Informe um arquivo ou um link para o material didático";
	public static final String EDICAO_ANTES_DA_PUBLICACAO = "A edição não pode ser anterior à publicação";
	public static final String SO_COMUNICADO = "Somente comunicados são fixados e marcados como lidos";
	public static final String JA_FIXADA = "O comunicado já está fixado no topo do mural";
	public static final String NAO_FIXADA = "O comunicado não está fixado no topo do mural";
	public static final String NAO_DESTINATARIO = "Este comunicado não é para você";
	public static final String JA_LIDO = "Você já marcou este comunicado como lido";

	private final Optional<PostagemIdentificador> identificador;
	private final SalaIdentificador sala;
	private final TipoPostagemIdentificador tipo;
	private final TipoPostagemSistema modelo;
	private final Email autor;
	private final String titulo;
	private final LocalDateTime publicadaEm;
	private final Optional<LocalDateTime> editadaEm;
	private final Optional<String> texto;
	private final Optional<Link> link;
	private final Optional<Anexo> anexo;
	private final Optional<DadosAula> aula;
	private final Optional<DadosComunicado> comunicado;
	private final Optional<String> unidade;

	public Postagem(Optional<PostagemIdentificador> identificador, SalaIdentificador sala,
			TipoPostagemIdentificador tipo, TipoPostagemSistema modelo, Email autor, String titulo,
			LocalDateTime publicadaEm, Optional<LocalDateTime> editadaEm, Optional<String> texto, Optional<Link> link,
			Optional<Anexo> anexo, Optional<DadosAula> aula, Optional<DadosComunicado> comunicado,
			Optional<String> unidade) {
		this.identificador = Objects.requireNonNull(identificador);
		this.sala = Objects.requireNonNull(sala);
		this.tipo = Objects.requireNonNull(tipo);
		this.modelo = Objects.requireNonNull(modelo);
		this.autor = Objects.requireNonNull(autor);
		this.titulo = titulo == null ? "" : titulo.strip();
		this.publicadaEm = Objects.requireNonNull(publicadaEm);
		this.editadaEm = Objects.requireNonNull(editadaEm);
		this.texto = semBrancos(texto);
		this.link = Objects.requireNonNull(link);
		this.anexo = Objects.requireNonNull(anexo);
		this.aula = Objects.requireNonNull(aula);
		this.comunicado = Objects.requireNonNull(comunicado);
		this.unidade = semBrancos(unidade);

		validarCampos();
		Validate.isTrue(this.titulo.length() <= TITULO_TAMANHO, TITULO_LONGO);
		this.texto.ifPresent(valor -> Validate.isTrue(valor.length() <= TEXTO_TAMANHO, TEXTO_LONGO));
		this.unidade.ifPresent(valor -> Validate.isTrue(valor.length() <= UNIDADE_TAMANHO, UNIDADE_LONGA));
		this.editadaEm.ifPresent(
				momento -> Validate.isTrue(!momento.isBefore(publicadaEm), EDICAO_ANTES_DA_PUBLICACAO));
	}

	private static Optional<String> semBrancos(Optional<String> valor) {
		return Objects.requireNonNull(valor).map(String::strip).filter(texto -> !texto.isEmpty());
	}

	/** RN003: informa os campos obrigatórios que faltam e recusa os que não são do tipo. */
	private void validarCampos() {
		var faltam = new ArrayList<String>();
		if (titulo.isEmpty()) {
			faltam.add("título");
		}
		var indevidos = new ArrayList<String>();
		switch (modelo) {
		case AULA -> {
			if (aula.isEmpty()) {
				faltam.addAll(List.of("data", "horário de início", "link da aula"));
			}
			indevido(indevidos, link.isPresent(), "link");
			indevido(indevidos, anexo.isPresent(), "anexo");
			indevido(indevidos, comunicado.isPresent(), "destinatários");
			indevido(indevidos, unidade.isPresent(), "unidade ou assunto");
		}
		case COMUNICADO -> {
			falta(faltam, texto.isEmpty(), "mensagem");
			falta(faltam, comunicado.isEmpty(), "destinatários");
			indevido(indevidos, link.isPresent(), "link");
			indevido(indevidos, anexo.isPresent(), "anexo");
			indevido(indevidos, aula.isPresent(), "data e horário da aula");
			indevido(indevidos, unidade.isPresent(), "unidade ou assunto");
		}
		case MATERIAL_DIDATICO -> {
			falta(faltam, unidade.isEmpty(), "unidade ou assunto");
			indevido(indevidos, aula.isPresent(), "data e horário da aula");
			indevido(indevidos, comunicado.isPresent(), "destinatários");
		}
		case EXTRA -> {
			falta(faltam, texto.isEmpty(), "texto");
			indevido(indevidos, aula.isPresent(), "data e horário da aula");
			indevido(indevidos, comunicado.isPresent(), "destinatários");
			indevido(indevidos, unidade.isPresent(), "unidade ou assunto");
		}
		// Atividade, chamada e avaliação têm os dados nos agregados das suas funcionalidades.
		case ATIVIDADE, CHAMADA, AVALIACAO -> {
			indevido(indevidos, link.isPresent(), "link");
			indevido(indevidos, anexo.isPresent(), "anexo");
			indevido(indevidos, aula.isPresent(), "data e horário da aula");
			indevido(indevidos, comunicado.isPresent(), "destinatários");
			indevido(indevidos, unidade.isPresent(), "unidade ou assunto");
		}
		}
		Validate.isTrue(faltam.isEmpty(), FALTAM_CAMPOS + String.join(", ", faltam));
		Validate.isTrue(indevidos.isEmpty(), CAMPOS_INDEVIDOS + String.join(", ", indevidos));
		if (modelo == TipoPostagemSistema.MATERIAL_DIDATICO) {
			Validate.isTrue(anexo.isPresent() || link.isPresent(), MATERIAL_SEM_ARQUIVO_NEM_LINK);
		}
	}

	private static void falta(List<String> faltam, boolean condicao, String campo) {
		if (condicao) {
			faltam.add(campo);
		}
	}

	private static void indevido(List<String> indevidos, boolean condicao, String campo) {
		if (condicao) {
			indevidos.add(campo);
		}
	}

	private Postagem copiar(Email novoAutor, LocalDateTime novaPublicacao, Optional<LocalDateTime> novaEdicao,
			Optional<DadosComunicado> novoComunicado) {
		return new Postagem(identificador, sala, tipo, modelo, novoAutor, titulo, novaPublicacao, novaEdicao, texto,
				link, anexo, aula, novoComunicado, unidade);
	}

	/** A postagem nova, publicada agora por quem está logado, ainda sem edição nem leituras. */
	public Postagem publicadaPor(Email novoAutor, LocalDateTime momento) {
		Objects.requireNonNull(novoAutor);
		Objects.requireNonNull(momento);
		return copiar(novoAutor, momento, Optional.empty(), comunicado.map(DadosComunicado::semLeituras));
	}

	/** RN011: a edição mostra a data e a hora e zera as leituras do comunicado. */
	public Postagem editada(LocalDateTime momento) {
		Objects.requireNonNull(momento);
		return copiar(autor, publicadaEm, Optional.of(momento), comunicado.map(DadosComunicado::semLeituras));
	}

	/** RN010. */
	public Postagem fixar() {
		Validate.validState(ehComunicado(), SO_COMUNICADO);
		Validate.validState(!fixada(), JA_FIXADA);
		return copiar(autor, publicadaEm, editadaEm, comunicado.map(dados -> dados.comFixado(true)));
	}

	/** RN010. */
	public Postagem desafixar() {
		Validate.validState(ehComunicado(), SO_COMUNICADO);
		Validate.validState(fixada(), NAO_FIXADA);
		return copiar(autor, publicadaEm, editadaEm, comunicado.map(dados -> dados.comFixado(false)));
	}

	/** RN006: o aluno destinatário marca o comunicado como lido, uma vez. */
	public Postagem marcarComoLido(Email aluno, LocalDateTime momento) {
		Objects.requireNonNull(aluno);
		Objects.requireNonNull(momento);
		Validate.validState(ehComunicado(), SO_COMUNICADO);
		Validate.validState(visivelPara(aluno), NAO_DESTINATARIO);
		Validate.validState(!lidoPor(aluno), JA_LIDO);
		return copiar(autor, publicadaEm, editadaEm, comunicado.map(dados -> dados.lidoPor(aluno, momento)));
	}

	/**
	 * RN005: se um aluno da sala vê a postagem. Só o comunicado para alunos específicos fica escondido
	 * dos outros alunos; a equipe da sala vê tudo.
	 */
	public boolean visivelPara(Email aluno) {
		Objects.requireNonNull(aluno);
		return comunicado.map(dados -> dados.destinadoA(aluno)).orElse(true);
	}

	public boolean lidoPor(Email aluno) {
		Objects.requireNonNull(aluno);
		return comunicado.map(dados -> dados.lidoPor(aluno)).orElse(false);
	}

	/** Não é getter, para não entrar no JSON do agregado. */
	public boolean ehComunicado() {
		return modelo == TipoPostagemSistema.COMUNICADO && comunicado.isPresent();
	}

	public boolean fixada() {
		return comunicado.map(DadosComunicado::fixado).orElse(false);
	}

	/** Os destinatários escolhidos; vazio quando o comunicado é para a sala toda ou não é comunicado. */
	public Set<Email> destinatariosEscolhidos() {
		return comunicado.map(DadosComunicado::destinatarios).orElse(Set.of());
	}

	@Override
	public Optional<PostagemIdentificador> getIdentificador() {
		return identificador;
	}

	public SalaIdentificador getSala() {
		return sala;
	}

	public TipoPostagemIdentificador getTipo() {
		return tipo;
	}

	public TipoPostagemSistema getModelo() {
		return modelo;
	}

	public Email getAutor() {
		return autor;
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

	public Optional<Link> getLink() {
		return link;
	}

	public Optional<Anexo> getAnexo() {
		return anexo;
	}

	public Optional<DadosAula> getAula() {
		return aula;
	}

	public Optional<DadosComunicado> getComunicado() {
		return comunicado;
	}

	public Optional<String> getUnidade() {
		return unidade;
	}
}

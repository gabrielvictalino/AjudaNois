package br.com.ajudanois.ajudanois.dominio.selecao.historico;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.spi.IHistoricoAcademicoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.spi.ILeitorPdf;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Regras do histórico acadêmico da F03 - Executar processo seletivo: envio do PDF, extração das
 * disciplinas aprovadas e conferência pelo aluno (RN001 a RN006).
 */
public final class HistoricoAcademicoServico
		extends AgregadoServicoAbstrato<Email, HistoricoAcademico, HistoricoAcademicoAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe histórico acadêmico do aluno %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe histórico acadêmico do aluno %s";
	public static final String SEM_HISTORICO = "Você ainda não enviou o histórico acadêmico";
	public static final long TAMANHO_MAXIMO = 5L * 1024 * 1024;
	public static final String ARQUIVO_VAZIO = "Escolha o PDF do histórico acadêmico";
	public static final String ARQUIVO_GRANDE = "O PDF do histórico tem no máximo 5 MB";
	public static final String PDF_INVALIDO = "O arquivo enviado não é um PDF que possa ser lido";
	public static final String SEM_TEXTO = "O PDF não tem texto selecionável: envie o histórico emitido pela instituição, não uma foto ou digitalização";
	public static final String FORMATO_DESCONHECIDO = "O PDF não tem a seção de disciplinas no formato do histórico emitido pela instituição";
	public static final String SEM_MATRICULA = "Sua conta não tem matrícula cadastrada para conferir o histórico";
	public static final String MATRICULA_DIFERENTE_MODELO = "O histórico é da matrícula %s, mas a sua matrícula é %s";

	/** Os formatos de histórico conhecidos (padrão Strategy), na ordem em que são tentados. */
	private static final List<IFormatoHistorico> FORMATOS = List.of(new FormatoHistoricoAtual(),
			new FormatoHistoricoAnterior());

	private final IHistoricoAcademicoRepositorio repositorio;
	private final ILeitorPdf leitorPdf;

	public HistoricoAcademicoServico(ISegurancaServico segurancaServico, IHistoricoAcademicoRepositorio repositorio,
			ILeitorPdf leitorPdf) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.leitorPdf = Objects.requireNonNull(leitorPdf);
	}

	/**
	 * Só o aluno envia o histórico, e só ele vê e confere o próprio (RN013). A inclusão, a alteração e
	 * a exclusão diretas ficam fechadas: o histórico só muda pelo envio e pela conferência.
	 */
	@Override
	public HistoricoAcademicoAutorizacoes criarAutorizacoes(Optional<Email> identificador) {
		Objects.requireNonNull(identificador);
		var aluno = getSegurancaServico().possuiAutorizacao(Autorizacao.ALUNO.name());
		var proprio = aluno && identificador.map(email -> email.equals(alunoAtual())).orElse(false);
		return new HistoricoAcademicoAutorizacoes(proprio, aluno, proprio);
	}

	private Email alunoAtual() {
		return new Email(getSegurancaServico().getUsuario());
	}

	/** O histórico do aluno que está usando o sistema, se ele já enviou algum. */
	public Optional<HistoricoAcademico> buscarDoAluno() {
		var aluno = alunoAtual();
		if (!repositorio.existePorIdentificador(aluno)) {
			validarAutorizacao(Optional.of(aluno), HistoricoAcademicoAutorizacoes::getBuscar);
			return Optional.empty();
		}
		return Optional.of(buscar(aluno));
	}

	/**
	 * RN002 a RN004: lê o PDF, reconhece o formato, confere a matrícula e extrai as disciplinas
	 * aprovadas. O envio fica aguardando a conferência do aluno (RN005) e, quando confirmado,
	 * substitui o anterior (RN006).
	 */
	public HistoricoAcademico enviar(byte[] pdf, LocalDateTime agora) {
		Objects.requireNonNull(pdf);
		Objects.requireNonNull(agora);
		validarAutorizacao(Optional.empty(), HistoricoAcademicoAutorizacoes::getEnviar);
		Validate.isTrue(pdf.length > 0, ARQUIVO_VAZIO);
		Validate.isTrue(pdf.length <= TAMANHO_MAXIMO, ARQUIVO_GRANDE);

		var texto = leitorPdf.lerTexto(pdf);
		Validate.isTrue(!texto.isBlank(), SEM_TEXTO);
		var formato = FORMATOS.stream().filter(estrategia -> estrategia.reconhece(texto)).findFirst()
				.orElseThrow(() -> new IllegalArgumentException(FORMATO_DESCONHECIDO));
		var extraido = formato.extrair(texto);

		var aluno = alunoAtual();
		var matricula = repositorio.buscarMatricula(aluno)
				.orElseThrow(() -> new IllegalStateException(SEM_MATRICULA));
		Validate.isTrue(extraido.matricula().equals(matricula), MATRICULA_DIFERENTE_MODELO, extraido.matricula(),
				matricula);

		var envio = new EnvioHistorico(Semestre.de(agora.toLocalDate()), agora, matricula, formato.getNome(),
				extraido.aprovadas());

		if (repositorio.existePorIdentificador(aluno)) {
			var historico = repositorio.buscarPorIdentificador(aluno).enviar(envio);
			repositorio.alterar(historico);
			return historico;
		}
		return repositorio.incluir(HistoricoAcademico.novo(aluno).enviar(envio));
	}

	/** RN005 e RN006: o aluno confirma as disciplinas extraídas, e o envio passa a valer. */
	public void confirmar(LocalDate hoje) {
		Objects.requireNonNull(hoje);
		var historico = historicoParaConferir();
		repositorio.alterar(historico.confirmar(Semestre.de(hoje)));
	}

	/** O aluno desiste do envio que aguardava conferência; o histórico confirmado continua valendo. */
	public void descartar() {
		var historico = historicoParaConferir().descartar();
		if (historico.isVazio()) {
			repositorio.excluir(historico.getAluno());
		} else {
			repositorio.alterar(historico);
		}
	}

	private HistoricoAcademico historicoParaConferir() {
		var aluno = alunoAtual();
		validarAutorizacao(Optional.of(aluno), HistoricoAcademicoAutorizacoes::getConferir);
		Validate.validState(repositorio.existePorIdentificador(aluno), SEM_HISTORICO);
		return repositorio.buscarPorIdentificador(aluno);
	}

	/** RN001: se o aluno tem histórico confirmado no semestre do dia informado. */
	public boolean valeNoSemestre(Email aluno, LocalDate hoje) {
		Objects.requireNonNull(aluno);
		Objects.requireNonNull(hoje);
		return repositorio.existePorIdentificador(aluno)
				&& repositorio.buscarPorIdentificador(aluno).valeNoSemestre(Semestre.de(hoje));
	}
}

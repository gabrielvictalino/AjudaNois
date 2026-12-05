package br.com.ajudanois.ajudanois.dominio.selecao.historico;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import org.apache.commons.lang3.Validate;

/**
 * RN002 e RN004 da F03: reconhece o formato do texto do PDF do histórico emitido pela instituição e
 * extrai dele a matrícula e as disciplinas, com a situação de cada uma; quem filtra as aprovadas é o
 * {@link HistoricoExtraido}. A instituição emite três modelos:
 *
 * <pre>
 * Modelo atual                                      Modelo anterior (matrizes antigas)
 * HISTÓRICO ACADÊMICO                               HISTORICO ESCOLAR
 * Matrícula: 2024100010                             MATRICULA 2024100010
 * Código Disciplina Média Situação                  DISCIPLINAS CURSADAS
 * 2024.1 00008 ALGORITMOS ... 7,86 Aprovado         2023.2 | 00008 | ALGORITMOS ... | 7.86 | APR
 *
 * Modelo com período e série
 * Histórico
 * Matrícula: 2024100010 Ingresso em: 19/07/2024 por ENEM
 * Período Série Disciplina Créditos CH Média Situação
 * 2/2025 3 00008 - ALGORITMOS E ESTRUTURA DE DADOS 1 60 7.86 Aprovado
 * - - 6 00026 - APRENDIZADO DE MÁQUINA 1 60 - Pendente
 * </pre>
 *
 * No modelo atual, o semestre no começo da linha é opcional, a média usa vírgula e a situação vem por
 * extenso. No anterior, as colunas são separadas por barras, a média usa ponto e a situação vem
 * abreviada (APR = aprovado). No modelo com período e série, o período vem como semestre/ano (ou "- -"
 * quando a disciplina ainda não foi cursada), um hífen separa o código do nome, os créditos e a carga
 * horária vêm antes da média, que usa ponto, e a situação vem por extenso; as disciplinas sem média
 * ("Matriculado" e "Pendente") não foram aprovadas e ficam de fora.
 */
public final class ExtratorHistorico {
	public static final String MODELO_ATUAL = "Histórico acadêmico (modelo atual)";
	public static final String MODELO_ANTERIOR = "Histórico escolar (modelo anterior)";
	public static final String MODELO_PERIODO_SERIE = "Histórico (modelo com período e série)";

	private static final Pattern TITULO_ATUAL = Pattern.compile("HIST[ÓO]RICO ACAD[ÊE]MICO", Pattern.CASE_INSENSITIVE);
	private static final Pattern CABECALHO_ATUAL = Pattern.compile(
			"^\\s*C[óo]digo\\s+Disciplina\\s+M[ée]dia\\s+Situa[çc][ãa]o\\s*$",
			Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
	private static final Pattern MATRICULA_ATUAL = Pattern.compile("Matr[íi]cula:\\s*(\\d+)", Pattern.CASE_INSENSITIVE);
	private static final Pattern DISCIPLINA_ATUAL = Pattern.compile(
			"^\\s*(?:\\d{4}\\.[12]\\s+)?(\\d{3,10})\\s+(.+?)\\s+(\\d{1,2},\\d{1,2})\\s+(\\p{L}[\\p{L} ]*?)\\s*$",
			Pattern.MULTILINE);

	private static final Pattern TITULO_ANTERIOR = Pattern.compile("HISTORICO ESCOLAR");
	private static final Pattern SECAO_ANTERIOR = Pattern.compile("^\\s*DISCIPLINAS CURSADAS\\s*$", Pattern.MULTILINE);
	private static final Pattern MATRICULA_ANTERIOR = Pattern.compile("MATRICULA\\s+(\\d+)");
	private static final Pattern DISCIPLINA_ANTERIOR = Pattern.compile(
			"^\\s*\\d{4}\\.[12]\\s*\\|\\s*(\\d{3,10})\\s*\\|\\s*(.+?)\\s*\\|\\s*(\\d{1,2}\\.\\d{1,2})\\s*\\|\\s*([A-Z]{3})\\s*$",
			Pattern.MULTILINE);
	private static final String APROVADO_ANTERIOR = "APR";

	private static final Pattern TITULO_PERIODO_SERIE = Pattern.compile("^\\s*Hist[óo]rico\\s*$",
			Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
	private static final Pattern CABECALHO_PERIODO_SERIE = Pattern.compile(
			"^\\s*Per[íi]odo\\s+S[ée]rie\\s+Disciplina\\s+Cr[ée]ditos\\s+CH\\s+M[ée]dia\\s+Situa[çc][ãa]o\\s*$",
			Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
	private static final Pattern DISCIPLINA_PERIODO_SERIE = Pattern.compile(
			"^\\s*[12]/\\d{4}\\s+\\d{1,2}\\s+(\\d{3,10})\\s+-\\s+(.+?)\\s+\\d+\\s+\\d+\\s+(\\d{1,2}[.,]\\d{1,2})\\s+(\\p{L}[\\p{L} ]*?)\\s*$",
			Pattern.MULTILINE);

	private ExtratorHistorico() {
	}

	/** RN002: o nome do modelo do texto, ou vazio se ele não tiver o cabeçalho e a seção de disciplinas de nenhum. */
	public static Optional<String> formato(String texto) {
		Objects.requireNonNull(texto);
		if (TITULO_ATUAL.matcher(texto).find() && CABECALHO_ATUAL.matcher(texto).find()) {
			return Optional.of(MODELO_ATUAL);
		}
		if (TITULO_ANTERIOR.matcher(texto).find() && SECAO_ANTERIOR.matcher(texto).find()) {
			return Optional.of(MODELO_ANTERIOR);
		}
		if (TITULO_PERIODO_SERIE.matcher(texto).find() && CABECALHO_PERIODO_SERIE.matcher(texto).find()) {
			return Optional.of(MODELO_PERIODO_SERIE);
		}
		return Optional.empty();
	}

	/**
	 * RN004: extrai a matrícula e todas as disciplinas do texto no modelo informado por
	 * {@link #formato(String)}.
	 */
	public static HistoricoExtraido extrair(String texto, String formato) {
		Objects.requireNonNull(texto);
		Objects.requireNonNull(formato);
		Validate.isTrue(
				formato.equals(MODELO_ATUAL) || formato.equals(MODELO_ANTERIOR) || formato.equals(MODELO_PERIODO_SERIE),
				"Modelo de histórico desconhecido: %s", formato);
		var anterior = formato.equals(MODELO_ANTERIOR);
		// O modelo com período e série mostra a matrícula do mesmo jeito que o atual.
		var matricula = (anterior ? MATRICULA_ANTERIOR : MATRICULA_ATUAL).matcher(texto);
		var numero = matricula.find() ? matricula.group(1) : "";

		var linhas = new ArrayList<HistoricoExtraido.Linha>();
		var padrao = anterior ? DISCIPLINA_ANTERIOR
				: formato.equals(MODELO_ATUAL) ? DISCIPLINA_ATUAL : DISCIPLINA_PERIODO_SERIE;
		var disciplinas = padrao.matcher(texto);
		while (disciplinas.find()) {
			var situacao = disciplinas.group(4).strip();
			var aprovada = anterior ? situacao.equals(APROVADO_ANTERIOR)
					: situacao.toLowerCase(Locale.ROOT).equals("aprovado");
			linhas.add(new HistoricoExtraido.Linha(disciplinas.group(1), disciplinas.group(2),
					HistoricoExtraido.lerMedia(disciplinas.group(3)), aprovada));
		}
		return new HistoricoExtraido(numero, linhas);
	}
}

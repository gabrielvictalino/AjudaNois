package br.com.ajudanois.ajudanois.dominio.selecao.historico;

import java.util.ArrayList;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Estratégia (padrão Strategy, ver {@link IFormatoHistorico}) do histórico escolar no modelo anterior
 * da instituição, ainda emitido para alunos de matrizes antigas:
 *
 * <pre>
 * HISTORICO ESCOLAR
 * MATRICULA 2024100010
 * DISCIPLINAS CURSADAS
 * 2023.2 | 00008 | ALGORITMOS E ESTRUTURA DE DADOS | 7.86 | APR
 * 2023.2 | 00030 | CALCULO I | 4.20 | REP
 * </pre>
 *
 * As colunas são separadas por barras, a média usa ponto e a situação vem abreviada (APR = aprovado).
 */
public final class FormatoHistoricoAnterior implements IFormatoHistorico {
	public static final String NOME = "Histórico escolar (modelo anterior)";

	private static final Pattern TITULO = Pattern.compile("HISTORICO ESCOLAR");
	private static final Pattern SECAO = Pattern.compile("^\\s*DISCIPLINAS CURSADAS\\s*$", Pattern.MULTILINE);
	private static final Pattern MATRICULA = Pattern.compile("MATRICULA\\s+(\\d+)");
	private static final Pattern DISCIPLINA = Pattern.compile(
			"^\\s*\\d{4}\\.[12]\\s*\\|\\s*(\\d{3,10})\\s*\\|\\s*(.+?)\\s*\\|\\s*(\\d{1,2}\\.\\d{1,2})\\s*\\|\\s*([A-Z]{3})\\s*$",
			Pattern.MULTILINE);
	private static final String APROVADO = "APR";

	@Override
	public String getNome() {
		return NOME;
	}

	@Override
	public boolean reconhece(String texto) {
		Objects.requireNonNull(texto);
		return TITULO.matcher(texto).find() && SECAO.matcher(texto).find();
	}

	@Override
	public HistoricoExtraido extrair(String texto) {
		Objects.requireNonNull(texto);
		var matricula = MATRICULA.matcher(texto);
		var numero = matricula.find() ? matricula.group(1) : "";

		var linhas = new ArrayList<HistoricoExtraido.Linha>();
		var disciplinas = DISCIPLINA.matcher(texto);
		while (disciplinas.find()) {
			linhas.add(new HistoricoExtraido.Linha(disciplinas.group(1), disciplinas.group(2),
					HistoricoExtraido.lerMedia(disciplinas.group(3)), disciplinas.group(4).equals(APROVADO)));
		}
		return new HistoricoExtraido(numero, linhas);
	}
}

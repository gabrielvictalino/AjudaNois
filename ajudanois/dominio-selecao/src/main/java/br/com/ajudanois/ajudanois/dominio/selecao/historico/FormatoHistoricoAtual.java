package br.com.ajudanois.ajudanois.dominio.selecao.historico;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Estratégia (padrão Strategy, ver {@link IFormatoHistorico}) do histórico acadêmico no modelo atual
 * da instituição:
 *
 * <pre>
 * HISTÓRICO ACADÊMICO
 * Matrícula: 2024100010
 * Código Disciplina Média Situação
 * 2024.1 00008 ALGORITMOS E ESTRUTURA DE DADOS 7,86 Aprovado
 * 2024.1 00030 CÁLCULO I 4,20 Reprovado
 * </pre>
 *
 * O semestre no começo da linha é opcional, a média usa vírgula e a situação vem por extenso.
 */
public final class FormatoHistoricoAtual implements IFormatoHistorico {
	public static final String NOME = "Histórico acadêmico (modelo atual)";

	private static final Pattern TITULO = Pattern.compile("HIST[ÓO]RICO ACAD[ÊE]MICO", Pattern.CASE_INSENSITIVE);
	private static final Pattern CABECALHO = Pattern.compile(
			"^\\s*C[óo]digo\\s+Disciplina\\s+M[ée]dia\\s+Situa[çc][ãa]o\\s*$",
			Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
	private static final Pattern MATRICULA = Pattern.compile("Matr[íi]cula:\\s*(\\d+)", Pattern.CASE_INSENSITIVE);
	private static final Pattern DISCIPLINA = Pattern.compile(
			"^\\s*(?:\\d{4}\\.[12]\\s+)?(\\d{3,10})\\s+(.+?)\\s+(\\d{1,2},\\d{1,2})\\s+(\\p{L}[\\p{L} ]*?)\\s*$",
			Pattern.MULTILINE);

	@Override
	public String getNome() {
		return NOME;
	}

	@Override
	public boolean reconhece(String texto) {
		Objects.requireNonNull(texto);
		return TITULO.matcher(texto).find() && CABECALHO.matcher(texto).find();
	}

	@Override
	public HistoricoExtraido extrair(String texto) {
		Objects.requireNonNull(texto);
		var matricula = MATRICULA.matcher(texto);
		var numero = matricula.find() ? matricula.group(1) : "";

		var linhas = new ArrayList<HistoricoExtraido.Linha>();
		var disciplinas = DISCIPLINA.matcher(texto);
		while (disciplinas.find()) {
			var situacao = disciplinas.group(4).strip().toLowerCase(Locale.ROOT);
			linhas.add(new HistoricoExtraido.Linha(disciplinas.group(1), disciplinas.group(2),
					HistoricoExtraido.lerMedia(disciplinas.group(3)), situacao.equals("aprovado")));
		}
		return new HistoricoExtraido(numero, linhas);
	}
}

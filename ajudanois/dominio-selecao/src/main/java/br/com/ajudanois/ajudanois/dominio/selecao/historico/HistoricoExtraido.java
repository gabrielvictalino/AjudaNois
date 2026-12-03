package br.com.ajudanois.ajudanois.dominio.selecao.historico;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaCodigo;

/** O que uma estratégia de formato ({@link IFormatoHistorico}) leu do texto do PDF. */
public record HistoricoExtraido(String matricula, List<Linha> disciplinas) {
	public static final String SEM_MATRICULA = "O histórico não mostra a matrícula do aluno";

	/** Uma disciplina como aparece no histórico, com qualquer situação. */
	public record Linha(String codigo, String nome, BigDecimal media, boolean aprovada) {
		public Linha {
			Objects.requireNonNull(codigo);
			Objects.requireNonNull(nome);
			Objects.requireNonNull(media);
		}
	}

	public HistoricoExtraido {
		Validate.notBlank(matricula, SEM_MATRICULA);
		disciplinas = List.copyOf(disciplinas);
	}

	/**
	 * RN004: só as disciplinas com situação "Aprovado"; as demais são descartadas. Se a mesma
	 * disciplina aparece aprovada mais de uma vez, vale a maior média.
	 */
	public List<DisciplinaAprovada> aprovadas() {
		var porCodigo = new LinkedHashMap<String, DisciplinaAprovada>();
		for (var linha : disciplinas) {
			if (!linha.aprovada()) {
				continue;
			}
			var disciplina = new DisciplinaAprovada(new MateriaCodigo(linha.codigo()), linha.nome(), linha.media());
			porCodigo.merge(linha.codigo(), disciplina,
					(atual, nova) -> nova.getMedia().compareTo(atual.getMedia()) > 0 ? nova : atual);
		}
		return new ArrayList<>(porCodigo.values());
	}

	/** Média escrita com vírgula ou ponto, como "7,86" ou "7.86". */
	static BigDecimal lerMedia(String texto) {
		return new BigDecimal(texto.strip().replace(',', '.'));
	}
}

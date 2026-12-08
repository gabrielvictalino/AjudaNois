package br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

/**
 * Configuração de horas dos certificados (F08, RN003), única no sistema: quantas horas complementares
 * cada monitoria vale e quantas monitorias do aluno rendem horas.
 */
public final class ConfiguracaoHoras implements IAgregado<ConfiguracaoHorasIdentificador> {
	public static final int HORAS_PADRAO = 10;
	public static final int MONITORIAS_PADRAO = 2;

	public static final String HORAS_INVALIDAS = "As horas por monitoria devem ser um número inteiro maior que zero";
	public static final String MONITORIAS_INVALIDAS = "O número de monitorias que rendem horas deve ser um número inteiro maior que zero";

	private final Optional<ConfiguracaoHorasIdentificador> identificador;
	private final int horasPorMonitoria;
	private final int monitoriasComHoras;

	public ConfiguracaoHoras(Optional<ConfiguracaoHorasIdentificador> identificador, int horasPorMonitoria,
			int monitoriasComHoras) {
		this.identificador = Objects.requireNonNull(identificador);
		Validate.isTrue(horasPorMonitoria > 0, HORAS_INVALIDAS);
		Validate.isTrue(monitoriasComHoras > 0, MONITORIAS_INVALIDAS);
		this.horasPorMonitoria = horasPorMonitoria;
		this.monitoriasComHoras = monitoriasComHoras;
	}

	/** A configuração com que o sistema nasce: 10 horas e limite de 2 monitorias. */
	public static ConfiguracaoHoras padrao() {
		return new ConfiguracaoHoras(Optional.empty(), HORAS_PADRAO, MONITORIAS_PADRAO);
	}

	/**
	 * RN004 e RN005: as horas de um certificado aprovado agora: as que valiam quando o aluno se inscreveu
	 * no processo seletivo (as atuais, se a inscrição é antiga e não as guardou). Zero quando o aluno já
	 * atingiu o limite de monitorias com horas.
	 */
	public int horasPara(int monitoriasJaComHoras, Optional<Integer> horasNaInscricao) {
		Objects.requireNonNull(horasNaInscricao);
		Validate.isTrue(monitoriasJaComHoras >= 0);
		return monitoriasJaComHoras < monitoriasComHoras ? horasNaInscricao.orElse(horasPorMonitoria) : 0;
	}

	@Override
	public Optional<ConfiguracaoHorasIdentificador> getIdentificador() {
		return identificador;
	}

	public int getHorasPorMonitoria() {
		return horasPorMonitoria;
	}

	public int getMonitoriasComHoras() {
		return monitoriasComHoras;
	}
}

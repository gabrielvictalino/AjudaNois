package br.com.ajudanois.ajudanois.infraestrutura.certificacao.configuracaohoras;

import org.jspecify.annotations.Nullable;

import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.ConfiguracaoHoras;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;

/** Configuração de horas dos certificados (F08, RN003), única no sistema. */
@Entity
@Table(name = "CHR_CONFIGURACAO_HORAS")
public class ConfiguracaoHorasJpa implements IAgregadoJpa<ConfiguracaoHoras> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CHR_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "CHR_HORAS_POR_MONITORIA")
	@Min(1)
	private int horasPorMonitoria;

	@Column(name = "CHR_MONITORIAS_COM_HORAS")
	@Min(1)
	private int monitoriasComHoras;

	protected ConfiguracaoHorasJpa() {
	}

	public ConfiguracaoHorasJpa(@Nullable Long identificador, int horasPorMonitoria, int monitoriasComHoras) {
		this.identificador = identificador;
		this.horasPorMonitoria = horasPorMonitoria;
		this.monitoriasComHoras = monitoriasComHoras;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public int getHorasPorMonitoria() {
		return horasPorMonitoria;
	}

	public int getMonitoriasComHoras() {
		return monitoriasComHoras;
	}
}

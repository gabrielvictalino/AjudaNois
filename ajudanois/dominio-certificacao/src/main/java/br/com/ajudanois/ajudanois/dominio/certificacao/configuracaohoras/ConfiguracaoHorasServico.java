package br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.certificacao.configuracaohoras.spi.IConfiguracaoHorasRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * RN003: só a coordenação vê e altera a configuração de horas, que é única e nasce com os dados
 * iniciais do sistema. Por isso ninguém a inclui nem a exclui.
 */
public final class ConfiguracaoHorasServico extends
		AgregadoServicoAbstrato<ConfiguracaoHorasIdentificador, ConfiguracaoHoras, AgregadoAutorizacoes<ConfiguracaoHoras>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe configuração de horas com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma configuração de horas com o identificador %s";

	private final IConfiguracaoHorasRepositorio repositorio;

	public ConfiguracaoHorasServico(ISegurancaServico segurancaServico, IConfiguracaoHorasRepositorio repositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	@Override
	public AgregadoAutorizacoes<ConfiguracaoHoras> criarAutorizacoes(
			Optional<ConfiguracaoHorasIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var coordenador = getSegurancaServico().possuiAutorizacao(Autorizacao.COORDENADOR.name());
		return new AgregadoAutorizacoes<>(false, coordenador, coordenador, false);
	}

	/** A configuração atual, para a página de configurações da coordenação. */
	public Optional<ConfiguracaoHoras> atual() {
		validarAutorizacao(Optional.empty(), AgregadoAutorizacoes::getBuscar);
		return repositorio.atual();
	}
}

package br.com.ajudanois.ajudanois.infraestrutura.certificacao.assinatura;

import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.Assinatura;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.AssinaturaIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.AssinaturaServico;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.ImagemAssinatura;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.spi.IAssinaturaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class AssinaturaRepositorio
		extends AgregadoRepositorioAbstrato<AssinaturaIdentificador, Assinatura, Long, AssinaturaJpa>
		implements IAssinaturaRepositorio {
	private final IAssinaturaRepositorioJpa repositorioJpa;

	public AssinaturaRepositorio(IAssinaturaRepositorioJpa repositorioJpa) {
		super(repositorioJpa, AssinaturaServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	private static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	@Override
	protected AssinaturaJpa paraJpa(Assinatura agregado) {
		Objects.requireNonNull(agregado);
		var imagem = agregado.getImagem();
		return new AssinaturaJpa(agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null),
				agregado.getNome(), agregado.getCargo(), imagem.map(ImagemAssinatura::getTipo).orElse(null),
				imagem.map(ImagemAssinatura::getConteudo).orElse(null));
	}

	@Override
	protected Assinatura paraAgregado(AssinaturaJpa agregadoJpa) {
		Objects.requireNonNull(agregadoJpa);
		var tipo = agregadoJpa.getImagemTipo();
		var conteudo = agregadoJpa.getImagem();
		var imagem = tipo == null || conteudo == null ? Optional.<ImagemAssinatura>empty()
				: Optional.of(new ImagemAssinatura(tipo, conteudo));
		return new Assinatura(
				Optional.of(new AssinaturaIdentificador(Objects.requireNonNull(agregadoJpa.getIdentificador()).toString())),
				agregadoJpa.getNome(), agregadoJpa.getCargo(), imagem);
	}

	@Override
	protected Long paraIdentificadorJpa(AssinaturaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				AssinaturaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	@Override
	public boolean existePorIdentificador(AssinaturaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public Optional<Assinatura> atual() {
		return repositorioJpa.findFirstByOrderByIdentificadorAsc().map(this::paraAgregado);
	}
}

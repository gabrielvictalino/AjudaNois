package br.com.ajudanois.ajudanois.dominio.certificacao.assinatura;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.spi.IAssinaturaRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/**
 * Regras da assinatura dos certificados (RN001 e RN002). Só a coordenação cadastra, altera, remove a
 * imagem ou exclui. Os certificados emitidos têm a própria cópia e não mudam.
 */
public final class AssinaturaServico
		extends AgregadoServicoAbstrato<AssinaturaIdentificador, Assinatura, AssinaturaAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe assinatura com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma assinatura com o identificador %s";
	public static final String JA_EXISTE = "Já existe uma assinatura cadastrada: altere ou exclua a atual";

	private final IAssinaturaRepositorio repositorio;

	public AssinaturaServico(ISegurancaServico segurancaServico, IAssinaturaRepositorio repositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	@Override
	public AssinaturaAutorizacoes criarAutorizacoes(Optional<AssinaturaIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var coordenador = getSegurancaServico().possuiAutorizacao(Autorizacao.COORDENADOR.name());
		var comImagem = identificador.filter(repositorio::existePorIdentificador)
				.map(repositorio::buscarPorIdentificador).map(assinatura -> assinatura.getImagem().isPresent())
				.orElse(false);
		return new AssinaturaAutorizacoes(coordenador, coordenador, coordenador, coordenador,
				coordenador && comImagem);
	}

	/** A assinatura atual, com a prévia que a coordenação vê (RN001). */
	public Optional<Assinatura> atual() {
		validarAutorizacao(Optional.empty(), AssinaturaAutorizacoes::getBuscar);
		return repositorio.atual();
	}

	/** RN001: existe uma única assinatura no sistema. */
	@Override
	protected void validarInclusao(Assinatura agregado) {
		Objects.requireNonNull(agregado);
		Validate.validState(repositorio.atual().isEmpty(), JA_EXISTE);
	}

	/** RN002: a coordenação remove só a imagem, e o certificado passa a mostrar o nome escrito. */
	public void removerImagem(AssinaturaIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), AssinaturaAutorizacoes::getRemoverImagem);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).removerImagem());
	}
}

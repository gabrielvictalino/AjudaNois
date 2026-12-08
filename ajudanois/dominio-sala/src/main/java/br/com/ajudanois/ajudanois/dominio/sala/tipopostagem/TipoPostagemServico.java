package br.com.ajudanois.ajudanois.dominio.sala.tipopostagem;

import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.sala.tipopostagem.spi.ITipoPostagemRepositorio;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Regras da F01 - Gerenciamento de postagens. */
public final class TipoPostagemServico
		extends AgregadoServicoAbstrato<TipoPostagemIdentificador, TipoPostagem, TipoPostagemAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe tipo de postagem com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um tipo de postagem com o identificador %s";
	public static final String NOME_EXISTENTE_MODELO = "Já existe ou já existiu um tipo de postagem com o nome %s";
	public static final String COR_EXISTENTE_MODELO = "Já existe um tipo de postagem com a cor %s";
	public static final String SISTEMA_INDEVIDO = "Tipos de postagem do sistema não podem ser criados nem trocados";
	public static final String DESATIVACAO_INDEVIDA = "Para desativar ou reativar um tipo de postagem, use as ações de desativar e reativar";
	public static final String SISTEMA_NAO_ALTERA = "Os tipos de postagem do sistema não podem ser alterados";
	public static final String SISTEMA_NAO_EXCLUI = "Os tipos de postagem do sistema não podem ser excluídos";

	private final ITipoPostagemRepositorio repositorio;

	public TipoPostagemServico(ISegurancaServico segurancaServico, ITipoPostagemRepositorio repositorio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
	}

	/** RN001: só o coordenador gerencia; todos buscam, porque escolhem um tipo ao publicar. */
	@Override
	public TipoPostagemAutorizacoes criarAutorizacoes(Optional<TipoPostagemIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		var coordenador = getSegurancaServico().possuiAutorizacao(Autorizacao.COORDENADOR.name());
		return new TipoPostagemAutorizacoes(coordenador, true, coordenador, coordenador, coordenador, coordenador);
	}

	/**
	 * Cadastra os tipos do sistema que ainda não existem (RN005). Roda ao iniciar a aplicação, sem
	 * usuário autenticado.
	 */
	public void criarTiposDoSistema() {
		for (var sistema : TipoPostagemSistema.values()) {
			if (!repositorio.existePorSistema(sistema)) {
				repositorio.incluir(TipoPostagem.doSistema(sistema));
			}
		}
	}

	@Override
	protected void validarInclusao(TipoPostagem agregado) {
		Objects.requireNonNull(agregado);
		Validate.isTrue(!agregado.doSistema(), SISTEMA_INDEVIDO);
		Validate.isTrue(agregado.isAtivo(), DESATIVACAO_INDEVIDA);
	}

	/** RN002 e RN003: o nome e a cor não se repetem. */
	@Override
	protected void validarInclusaoAlteracao(TipoPostagem agregado) {
		Objects.requireNonNull(agregado);
		validarInexistencia(
				nome -> repositorio.existePorNome(TipoPostagem.normalizarNome(nome), agregado.getIdentificador()),
				agregado.getNome(), NOME_EXISTENTE_MODELO);
		validarInexistencia(cor -> repositorio.existePorCor(cor, agregado.getIdentificador()), agregado.getCor(),
				COR_EXISTENTE_MODELO);
	}

	/** RN005: só os tipos personalizados mudam. */
	@Override
	protected void validarAlteracao(TipoPostagem agregado) {
		Objects.requireNonNull(agregado);
		var atual = repositorio.buscarPorIdentificador(agregado.getIdentificador().orElseThrow());
		Validate.validState(!atual.doSistema(), SISTEMA_NAO_ALTERA);
		Validate.isTrue(!agregado.doSistema(), SISTEMA_INDEVIDO);
		Validate.isTrue(agregado.isAtivo() == atual.isAtivo(), DESATIVACAO_INDEVIDA);
	}

	@Override
	protected void validarExclusao(TipoPostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		Validate.validState(!repositorio.buscarPorIdentificador(identificador).doSistema(), SISTEMA_NAO_EXCLUI);
	}

	public void desativar(TipoPostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), TipoPostagemAutorizacoes::getDesativar);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).desativar());
	}

	public void reativar(TipoPostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), TipoPostagemAutorizacoes::getReativar);
		validarExistencia(identificador);
		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).reativar());
	}

	/** Quantas postagens usam o tipo, para a confirmação da exclusão (RN006). */
	public long contarPostagens(TipoPostagemIdentificador identificador) {
		Objects.requireNonNull(identificador);
		validarAutorizacao(Optional.of(identificador), TipoPostagemAutorizacoes::getBuscar);
		validarExistencia(identificador);
		return repositorio.contarPostagens(identificador);
	}
}

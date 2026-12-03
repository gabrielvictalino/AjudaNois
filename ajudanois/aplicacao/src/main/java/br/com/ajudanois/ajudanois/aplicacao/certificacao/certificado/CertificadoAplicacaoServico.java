package br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.spi.ICertificadoAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.Autorizacao;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.Certificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoServico;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CodigoCertificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.ConteudoCertificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.ModeloPdfCertificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.PreviaAval;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.SituacaoCertificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.spi.ICertificadoRepositorio;
import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** Consultas da F08 para as telas: a lista, a página do certificado, o PDF e a verificação pública. */
public final class CertificadoAplicacaoServico extends
		AgregadoAplicacaoServicoAbstrato<CertificadoIdentificador, Certificado, CertificadoAutorizacoes, CertificadoProjecao, CertificadoConsulta> {
	private final ICertificadoAplicacaoRepositorio aplicacaoRepositorio;
	private final CertificadoServico servico;
	private final ICertificadoRepositorio repositorio;
	private final ModeloPdfCertificado<?> modeloPdf;
	private final ISegurancaServico segurancaServico;

	public CertificadoAplicacaoServico(ICertificadoAplicacaoRepositorio aplicacaoRepositorio,
			CertificadoServico servico, ICertificadoRepositorio repositorio, ModeloPdfCertificado<?> modeloPdf,
			ISegurancaServico segurancaServico) {
		super(aplicacaoRepositorio, servico);
		this.aplicacaoRepositorio = Objects.requireNonNull(aplicacaoRepositorio);
		this.servico = Objects.requireNonNull(servico);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.modeloPdf = Objects.requireNonNull(modeloPdf);
		this.segurancaServico = Objects.requireNonNull(segurancaServico);
	}

	/**
	 * RN007 e RN013: a coordenação vê todos; o professor, os das matérias que leciona; o monitor, só os
	 * próprios.
	 */
	@Override
	public IConsultaResultado<CertificadoProjecao> pesquisar(CertificadoConsulta consulta) {
		Objects.requireNonNull(consulta);
		var coordenador = segurancaServico.possuiAutorizacao(Autorizacao.COORDENADOR.name());
		return super.pesquisar(consulta.comLeitor(segurancaServico.getUsuario(), coordenador));
	}

	private Certificado autorizado(CertificadoIdentificador identificador, boolean permitido) {
		if (!permitido) {
			throw new NaoAutorizadoExcecao("Ação não autorizada");
		}
		return repositorio.buscarPorIdentificador(identificador);
	}

	/** Página do certificado para quem pode vê-lo (RN007, RN013 e RN016). */
	public CertificadoDetalhes visualizar(CertificadoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var autorizacoes = servico.criarAutorizacoes(Optional.of(identificador));
		var certificado = autorizado(identificador, autorizacoes.getBuscar());
		var previa = autorizacoes.getAprovar() ? Optional.of(servico.previaAval(identificador))
				: Optional.<PreviaAval>empty();
		var assinatura = certificado.getAssinatura();
		return new CertificadoDetalhes(identificador.toString(), certificado.getCodigo().map(Object::toString),
				certificado.getMonitor().toString(), aplicacaoRepositorio.nome(certificado.getMonitor().toString()),
				aplicacaoRepositorio.materia(certificado.getMateria()), certificado.getSemestre().toString(),
				aplicacaoRepositorio.salas(certificado.getSalas()), certificado.getSituacao(), certificado.getHoras(),
				certificado.getEmitidoEm(), assinatura.map(copia -> copia.nome()),
				assinatura.map(copia -> copia.cargo()),
				certificado.getAprovadoPor().map(email -> aplicacaoRepositorio.nome(email.toString())),
				certificado.getObservacao(), certificado.getJustificativaRecusa(), certificado.getVersao(), previa,
				autorizacoes.getVerHistorico() ? certificado.getHistorico() : List.of(), autorizacoes);
	}

	/** Nome do arquivo do PDF, por exemplo "certificado-AN-2027-004.pdf". */
	public String nomeArquivo(CertificadoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return "certificado-" + repositorio.buscarPorIdentificador(identificador).getCodigo().orElseThrow() + ".pdf";
	}

	/** RN014: o PDF do certificado disponível, para o monitor, o professor da matéria e a coordenação. */
	public byte[] pdf(CertificadoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		var certificado = autorizado(identificador,
				servico.criarAutorizacoes(Optional.of(identificador)).getBaixar());
		var assinatura = certificado.getAssinatura().orElseThrow();
		return modeloPdf.gerar(new ConteudoCertificado(aplicacaoRepositorio.nome(certificado.getMonitor().toString()),
				aplicacaoRepositorio.materia(certificado.getMateria()), certificado.getSemestre().toString(),
				aplicacaoRepositorio.salas(certificado.getSalas()), certificado.getHoras().orElseThrow(),
				certificado.getEmitidoEm().orElseThrow(), certificado.getVersao(), assinatura.nome(), assinatura.cargo(),
				assinatura.imagem(), certificado.getCodigo().orElseThrow().toString()));
	}

	/** RN015: qualquer pessoa, sem login, vê se o código é de um certificado válido, cancelado ou inexistente. */
	public VerificacaoCertificado verificar(String texto) {
		Objects.requireNonNull(texto);
		CodigoCertificado codigo;
		try {
			codigo = new CodigoCertificado(texto);
		} catch (IllegalArgumentException excecao) {
			return VerificacaoCertificado.sem(texto.strip(), VerificacaoCertificado.Resultado.INEXISTENTE);
		}
		var encontrado = servico.verificar(codigo)
				.filter(certificado -> certificado.getSituacao() != SituacaoCertificado.AGUARDANDO_AVAL);
		if (encontrado.isEmpty()) {
			return VerificacaoCertificado.sem(codigo.toString(), VerificacaoCertificado.Resultado.INEXISTENTE);
		}
		var certificado = encontrado.get();
		if (!certificado.valido()) {
			return VerificacaoCertificado.sem(codigo.toString(), VerificacaoCertificado.Resultado.CANCELADO);
		}
		return new VerificacaoCertificado(codigo.toString(), VerificacaoCertificado.Resultado.VALIDO,
				Optional.of(aplicacaoRepositorio.nome(certificado.getMonitor().toString())),
				Optional.of(aplicacaoRepositorio.materia(certificado.getMateria())),
				Optional.of(certificado.getSemestre().toString()), certificado.getHoras(), certificado.getEmitidoEm());
	}
}

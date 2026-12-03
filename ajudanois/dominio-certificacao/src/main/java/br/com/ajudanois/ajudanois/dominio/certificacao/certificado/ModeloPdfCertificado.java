package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * RN014: roteiro do PDF do certificado (Template method). A ordem das partes é fixa: página em
 * paisagem, título, texto, dados, assinatura e código público. A infraestrutura escreve cada parte
 * com a biblioteca de PDF; {@code D} é o documento que ela vai montando.
 */
public abstract class ModeloPdfCertificado<D> {
	protected static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	public final byte[] gerar(ConteudoCertificado conteudo) {
		Objects.requireNonNull(conteudo);
		var documento = abrirPaginaPaisagem();
		escreverTitulo(documento, "Certificado de monitoria");
		escreverTexto(documento, "Certificamos que " + conteudo.monitor() + " atuou como monitor(a) de "
				+ conteudo.materia() + " no semestre " + conteudo.semestre() + ".");
		escreverDado(documento, "Salas", String.join(", ", conteudo.salas()));
		escreverDado(documento, "Horas", conteudo.textoHoras());
		escreverDado(documento, "Emitido em", DATA.format(conteudo.emitidoEm()));
		escreverDado(documento, "Versão", String.valueOf(conteudo.versao()));
		escreverAssinatura(documento, conteudo);
		escreverCodigo(documento, "Código de verificação: " + conteudo.codigo());
		return fechar(documento);
	}

	protected abstract D abrirPaginaPaisagem();

	protected abstract void escreverTitulo(D documento, String titulo);

	protected abstract void escreverTexto(D documento, String texto);

	protected abstract void escreverDado(D documento, String rotulo, String valor);

	/** RN001: com imagem, a imagem acima do nome; sem imagem, o nome escrito. */
	protected abstract void escreverAssinatura(D documento, ConteudoCertificado conteudo);

	protected abstract void escreverCodigo(D documento, String codigo);

	protected abstract byte[] fechar(D documento);
}

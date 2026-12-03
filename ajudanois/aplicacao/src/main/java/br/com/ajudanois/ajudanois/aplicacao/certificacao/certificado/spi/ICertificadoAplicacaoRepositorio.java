package br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.spi;

import java.util.List;

import br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.CertificadoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.CertificadoProjecao;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface ICertificadoAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<CertificadoProjecao, CertificadoConsulta> {
	/** Nome cadastrado do usuário (F09) ou, sem nome, o próprio e-mail. */
	String nome(String email);

	/** A matéria como "código · nome" (F10). */
	String materia(MateriaIdentificador materia);

	/** Nomes das salas (F04), na mesma ordem; a sala apagada de vez aparece como "Sala removida". */
	List<String> salas(List<SalaIdentificador> salas);
}

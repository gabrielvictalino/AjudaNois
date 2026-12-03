package br.com.ajudanois.ajudanois.dominio.certificacao.certificado.spi;

import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.Certificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CodigoCertificado;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface ICertificadoRepositorio extends IAgregadoRepositorio<CertificadoIdentificador, Certificado> {
	/** RN006: se o aluno já tem certificado da matéria no semestre, em qualquer situação. */
	boolean existePara(Email monitor, MateriaIdentificador materia, Semestre semestre);

	/** RN010: se há um certificado aguardando aval ou disponível do monitor, da matéria e do semestre. */
	boolean existeAtivo(Email monitor, MateriaIdentificador materia, Semestre semestre);

	/** RN005: certificados disponíveis com horas do aluno, em todo o curso. */
	int contarComHoras(Email monitor);

	/** RN013: soma das horas dos certificados disponíveis do aluno. */
	int somarHoras(Email monitor);

	/** RN008: quantos códigos públicos já foram dados no ano, para numerar o próximo. */
	long contarCodigosDoAno(int ano);

	/** RN015: o certificado com o código público. */
	Optional<Certificado> buscarPorCodigo(CodigoCertificado codigo);

	/** RN013: se o aluno tem algum certificado. */
	boolean existePorMonitor(Email monitor);
}

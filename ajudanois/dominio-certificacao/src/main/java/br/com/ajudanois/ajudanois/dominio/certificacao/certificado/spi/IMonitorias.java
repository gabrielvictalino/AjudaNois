package br.com.ajudanois.ajudanois.dominio.certificacao.certificado.spi;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.Monitoria;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;

/** Monitorias lidas da seleção (F02) e das salas (F04), sem copiar dados delas. */
public interface IMonitorias {
	/**
	 * RN006: uma monitoria por aluno e matéria aprovados em processos seletivos do semestre, com todas
	 * as salas em que foi alocado.
	 */
	List<Monitoria> doSemestre(Semestre semestre);

	/** RN013: se o aluno é monitor de alguma sala ou já foi aprovado em algum processo seletivo. */
	boolean ehMonitor(Email aluno);
}

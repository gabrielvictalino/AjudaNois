package br.com.ajudanois.ajudanois.infraestrutura.certificacao.certificado;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.Monitoria;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.spi.IMonitorias;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.SituacaoInscricao;

/** Lê as monitorias das inscrições aprovadas (F02) e dos monitores das salas (F04). */
public class Monitorias implements IMonitorias {
	private final ICertificadoRepositorioJpa repositorioJpa;

	public Monitorias(ICertificadoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	/** RN006: as alocações do mesmo aluno na mesma matéria viram uma monitoria só, com todas as salas. */
	@Override
	public List<Monitoria> doSemestre(Semestre semestre) {
		Objects.requireNonNull(semestre);
		record Chave(String aluno, Long materia) {
		}
		var salasPorMonitoria = new LinkedHashMap<Chave, List<Long>>();
		for (var linha : repositorioJpa.alocacoesDoSemestre(semestre.toString(), SituacaoInscricao.APROVADA)) {
			var salas = salasPorMonitoria.computeIfAbsent(new Chave((String) linha[0], (Long) linha[1]),
					chave -> new ArrayList<>());
			var sala = (Long) linha[2];
			if (!salas.contains(sala)) {
				salas.add(sala);
			}
		}
		return salasPorMonitoria.entrySet().stream()
				.map(entrada -> new Monitoria(new Email(entrada.getKey().aluno()),
						new MateriaIdentificador(entrada.getKey().materia().toString()), semestre,
						entrada.getValue().stream().map(sala -> new SalaIdentificador(sala.toString())).toList()))
				.toList();
	}

	@Override
	public boolean ehMonitor(Email aluno) {
		Objects.requireNonNull(aluno);
		return repositorioJpa.monitorDeSala(aluno.toString())
				|| repositorioJpa.aprovadoEmProcesso(aluno.toString(), SituacaoInscricao.APROVADA);
	}
}

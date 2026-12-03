package br.com.ajudanois.ajudanois.infraestrutura.certificacao.certificado;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.CertificadoConsulta;
import br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.CertificadoOrdenacao;
import br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.CertificadoProjecao;
import br.com.ajudanois.ajudanois.aplicacao.certificacao.certificado.spi.ICertificadoAplicacaoRepositorio;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

public class CertificadoAplicacaoRepositorio extends
		AgregadoAplicacaoRepositorioAbstrato<CertificadoProjecao, CertificadoOrdenacao, CertificadoConsulta>
		implements ICertificadoAplicacaoRepositorio {
	public static final String SALA_REMOVIDA = "Sala removida";

	private final ICertificadoRepositorioJpa repositorioJpa;

	public CertificadoAplicacaoRepositorio(ICertificadoRepositorioJpa repositorioJpa) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	/** Sem leitor, ninguém vê nada: o serviço de aplicação sempre o preenche. */
	@Override
	protected Page<CertificadoProjecao> pesquisar(CertificadoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		return repositorioJpa.pesquisar(consulta.getSituacao().orElse(null), consulta.getSemestre().orElse(null),
				paraLike(consulta.getMonitor()), consulta.getLeitor().orElse(""), consulta.getTodos().orElse(false),
				pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(CertificadoOrdenacao ordenacao) {
		Objects.requireNonNull(ordenacao);
		return switch (ordenacao) {
		case IDENTIFICADOR -> "identificador";
		case SEMESTRE -> "semestre";
		case EMISSAO -> "emitidoEm";
		};
	}

	@Override
	public String nome(String email) {
		Objects.requireNonNull(email);
		return repositorioJpa.nomeDoUsuario(email).orElse(email);
	}

	@Override
	public String materia(MateriaIdentificador materia) {
		Objects.requireNonNull(materia);
		return CertificadoRepositorio.converter(materia.toString()).flatMap(repositorioJpa::nomeDaMateria)
				.orElse(materia.toString());
	}

	@Override
	public List<String> salas(List<SalaIdentificador> salas) {
		Objects.requireNonNull(salas);
		var identificadores = salas.stream().map(sala -> CertificadoRepositorio.converter(sala.toString()).orElse(-1L))
				.toList();
		var nomes = new HashMap<Long, String>();
		for (var linha : repositorioJpa.nomesDasSalas(identificadores)) {
			nomes.put((Long) linha[0], (String) linha[1]);
		}
		return identificadores.stream().map(sala -> nomes.getOrDefault(sala, SALA_REMOVIDA)).toList();
	}
}

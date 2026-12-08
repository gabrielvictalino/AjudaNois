package br.com.ajudanois.ajudanois.infraestrutura.certificacao.certificado;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.CopiaAssinatura;
import br.com.ajudanois.ajudanois.dominio.certificacao.assinatura.ImagemAssinatura;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.Certificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoIdentificador;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CertificadoServico;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.CodigoCertificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.EventoCertificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.SituacaoCertificado;
import br.com.ajudanois.ajudanois.dominio.certificacao.certificado.spi.ICertificadoRepositorio;
import br.com.ajudanois.ajudanois.dominio.selecao.historico.Semestre;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public class CertificadoRepositorio
		extends AgregadoRepositorioAbstrato<CertificadoIdentificador, Certificado, Long, CertificadoJpa>
		implements ICertificadoRepositorio {
	private static final List<SituacaoCertificado> ATIVAS = List.of(SituacaoCertificado.AGUARDANDO_AVAL,
			SituacaoCertificado.DISPONIVEL);

	private final ICertificadoRepositorioJpa repositorioJpa;

	public CertificadoRepositorio(ICertificadoRepositorioJpa repositorioJpa) {
		super(repositorioJpa, CertificadoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
	}

	static Optional<Long> converter(String valor) {
		try {
			return Optional.of(Long.valueOf(valor));
		} catch (NumberFormatException excecao) {
			return Optional.empty();
		}
	}

	private static Long materia(MateriaIdentificador materia) {
		return converter(materia.toString()).orElse(-1L);
	}

	@Override
	protected CertificadoJpa paraJpa(Certificado agregado) {
		Objects.requireNonNull(agregado);
		var assinatura = agregado.getAssinatura();
		var imagem = assinatura.flatMap(CopiaAssinatura::imagem);
		return new CertificadoJpa(agregado.getIdentificador().map(this::paraIdentificadorJpa).orElse(null),
				agregado.getCodigo().map(Object::toString).orElse(null), agregado.getMonitor().toString(),
				materia(agregado.getMateria()), agregado.getSemestre().toString(),
				agregado.getHorasNaInscricao().orElse(null), agregado.getSituacao(),
				agregado.getHoras().orElse(null), agregado.getEmitidoEm().orElse(null),
				assinatura.map(CopiaAssinatura::nome).orElse(null), assinatura.map(CopiaAssinatura::cargo).orElse(null),
				imagem.map(ImagemAssinatura::getTipo).orElse(null), imagem.map(ImagemAssinatura::getConteudo).orElse(null),
				agregado.getAprovadoPor().map(Object::toString).orElse(null), agregado.getObservacao().orElse(null),
				agregado.getJustificativaRecusa().orElse(null), agregado.getVersao(),
				agregado.getSalas().stream().map(sala -> converter(sala.toString()).orElse(-1L)).toList(),
				agregado.getHistorico().stream()
						.map(evento -> new EventoCertificadoJpa(evento.tipo(), evento.data(), evento.responsavel()))
						.toList());
	}

	@Override
	protected Certificado paraAgregado(CertificadoJpa jpa) {
		Objects.requireNonNull(jpa);
		var tipo = jpa.getAssinaturaImagemTipo();
		var conteudo = jpa.getAssinaturaImagem();
		var imagem = tipo == null || conteudo == null ? Optional.<ImagemAssinatura>empty()
				: Optional.of(new ImagemAssinatura(tipo, conteudo));
		var nome = jpa.getAssinaturaNome();
		var cargo = jpa.getAssinaturaCargo();
		var assinatura = nome == null || cargo == null ? Optional.<CopiaAssinatura>empty()
				: Optional.of(new CopiaAssinatura(nome, cargo, imagem));
		return new Certificado(
				Optional.of(new CertificadoIdentificador(Objects.requireNonNull(jpa.getIdentificador()).toString())),
				Optional.ofNullable(jpa.getCodigo()).map(CodigoCertificado::new), new Email(jpa.getMonitor()),
				new MateriaIdentificador(jpa.getMateria().toString()), Semestre.ler(jpa.getSemestre()),
				jpa.getSalas().stream().map(sala -> new SalaIdentificador(sala.toString())).toList(),
				Optional.ofNullable(jpa.getHorasNaInscricao()), jpa.getSituacao(),
				Optional.ofNullable(jpa.getHoras()), Optional.ofNullable(jpa.getEmitidoEm()), assinatura,
				Optional.ofNullable(jpa.getAprovadoPor()).map(Email::new), Optional.ofNullable(jpa.getObservacao()),
				Optional.ofNullable(jpa.getJustificativaRecusa()), jpa.getVersao(),
				jpa.getHistorico().stream().map(evento -> new EventoCertificado(evento.getTipo(), evento.getData(),
						evento.getResponsavel())).toList());
	}

	@Override
	protected Long paraIdentificadorJpa(CertificadoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).orElseThrow(() -> new AgregadoInexistenteExcecao(
				CertificadoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador)));
	}

	/** Um valor que não é número não identifica nenhum certificado. */
	@Override
	public boolean existePorIdentificador(CertificadoIdentificador identificador) {
		Objects.requireNonNull(identificador);
		return converter(identificador.toString()).map(repositorioJpa::existsById).orElse(false);
	}

	@Override
	public boolean existePara(Email monitor, MateriaIdentificador materia, Semestre semestre) {
		return repositorioJpa.existsByMonitorAndMateriaAndSemestre(monitor.toString(), materia(materia),
				semestre.toString());
	}

	@Override
	public boolean existeAtivo(Email monitor, MateriaIdentificador materia, Semestre semestre) {
		return repositorioJpa.existsByMonitorAndMateriaAndSemestreAndSituacaoIn(monitor.toString(),
				materia(materia), semestre.toString(), ATIVAS);
	}

	@Override
	public int contarComHoras(Email monitor) {
		return Math.toIntExact(repositorioJpa.contarComHoras(monitor.toString(), SituacaoCertificado.DISPONIVEL));
	}

	@Override
	public int somarHoras(Email monitor) {
		return Math.toIntExact(repositorioJpa.somarHoras(monitor.toString(), SituacaoCertificado.DISPONIVEL));
	}

	@Override
	public long contarCodigosDoAno(int ano) {
		return repositorioJpa.countByCodigoStartingWith("AN-%04d-".formatted(ano));
	}

	@Override
	public Optional<Certificado> buscarPorCodigo(CodigoCertificado codigo) {
		Objects.requireNonNull(codigo);
		return repositorioJpa.findByCodigo(codigo.toString()).map(this::paraAgregado);
	}

	@Override
	public boolean existePorMonitor(Email monitor) {
		return repositorioJpa.existsByMonitor(monitor.toString());
	}
}

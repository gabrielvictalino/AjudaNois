package br.com.ajudanois.ajudanois.ui.backend.administrativo.sala;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.ConvitePendente;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.MateriaOpcao;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.SalaAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.SalaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.SalaDetalhes;
import br.com.ajudanois.ajudanois.aplicacao.administrativo.sala.SalaProjecao;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.materia.MateriaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.ResultadoConvite;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.Sala;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * F04 - Gerenciamento de salas. A sala é criada e editada pelos dados do formulário ({@link DadosSala}):
 * participantes, código, convites e situação mudam só pelas ações próprias.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "administrativo/sala")
public class SalaControlador
		extends AgregadoControladorAbstrato<SalaIdentificador, Sala, SalaAutorizacoes, SalaProjecao, SalaConsulta> {
	/** Dados do formulário de criação e edição. */
	public record DadosSala(String nome, String materia, @Nullable String descricao, @Nullable List<String> professores,
			int maximoMonitores) {
		Set<Email> emailsProfessores() {
			return professores == null ? Set.of()
					: professores.stream().filter(texto -> !texto.isBlank()).map(Email::new).collect(Collectors.toSet());
		}
	}

	public record Identificador(SalaIdentificador identificador) {
	}

	public record PedidoConvite(String emails) {
	}

	public record PedidoEntrada(String codigo) {
	}

	public record PedidoRemocao(String email) {
	}

	public record NovoCodigo(String codigo) {
	}

	private final SalaServico servico;
	private final SalaAplicacaoServico servicoAplicacao;

	public SalaControlador(SalaServico servico, SalaAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
		this.servicoAplicacao = Objects.requireNonNull(servicoAplicacao);
	}

	@GetMapping("{identificador}/visualizacao")
	public SalaDetalhes visualizacao(@PathVariable SalaIdentificador identificador) {
		return servicoAplicacao.visualizar(Objects.requireNonNull(identificador));
	}

	@GetMapping("{identificador}/participantes")
	public SalaDetalhes participantes(@PathVariable SalaIdentificador identificador) {
		return servicoAplicacao.visualizar(Objects.requireNonNull(identificador));
	}

	@GetMapping("materias")
	public List<MateriaOpcao> materias() {
		return servicoAplicacao.materiasParaSala();
	}

	@GetMapping("convites")
	public List<ConvitePendente> convites() {
		return servicoAplicacao.meusConvites();
	}

	@PostMapping("criar")
	public Identificador criar(@RequestBody DadosSala dados) {
		Objects.requireNonNull(dados);
		var sala = servico.criar(dados.nome(), new MateriaIdentificador(dados.materia()),
				Optional.ofNullable(dados.descricao()), dados.emailsProfessores(), dados.maximoMonitores());
		return new Identificador(sala.getIdentificador().orElseThrow());
	}

	@PostMapping("{identificador}/editar")
	public void editar(@PathVariable SalaIdentificador identificador, @RequestBody DadosSala dados) {
		Objects.requireNonNull(dados);
		servico.editar(Objects.requireNonNull(identificador), dados.nome(), new MateriaIdentificador(dados.materia()),
				Optional.ofNullable(dados.descricao()), dados.emailsProfessores(), dados.maximoMonitores());
	}

	@PostMapping("{identificador}/arquivar")
	public void arquivar(@PathVariable SalaIdentificador identificador) {
		servico.arquivar(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/desarquivar")
	public void desarquivar(@PathVariable SalaIdentificador identificador) {
		servico.desarquivar(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/restaurar")
	public void restaurar(@PathVariable SalaIdentificador identificador) {
		servico.restaurar(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/gerar-codigo")
	public NovoCodigo gerarCodigo(@PathVariable SalaIdentificador identificador) {
		return new NovoCodigo(servico.gerarCodigo(Objects.requireNonNull(identificador)).toString());
	}

	@PostMapping("{identificador}/convidar")
	public ResultadoConvite convidar(@PathVariable SalaIdentificador identificador,
			@RequestBody PedidoConvite pedido) {
		return servico.convidar(Objects.requireNonNull(identificador), Objects.requireNonNull(pedido).emails());
	}

	@PostMapping("entrar")
	public Identificador entrar(@RequestBody PedidoEntrada pedido) {
		return new Identificador(servico.entrar(Objects.requireNonNull(pedido).codigo()));
	}

	@PostMapping("{identificador}/aceitar-convite")
	public void aceitarConvite(@PathVariable SalaIdentificador identificador) {
		servico.aceitarConvite(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/recusar-convite")
	public void recusarConvite(@PathVariable SalaIdentificador identificador) {
		servico.recusarConvite(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/sair")
	public void sair(@PathVariable SalaIdentificador identificador) {
		servico.sair(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/remover-aluno")
	public void removerAluno(@PathVariable SalaIdentificador identificador, @RequestBody PedidoRemocao pedido) {
		servico.removerAluno(Objects.requireNonNull(identificador), new Email(Objects.requireNonNull(pedido).email()));
	}
}

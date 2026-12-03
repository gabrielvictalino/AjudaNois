package br.com.ajudanois.ajudanois.ui.backend.sala.chamada;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.AberturaChamada;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaAplicacaoServico;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaConsulta;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaDetalhes;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaNoMural;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.ChamadaProjecao;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.FrequenciaSala;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.PresencaNaSala;
import br.com.ajudanois.ajudanois.aplicacao.sala.chamada.PresencaPeloLink;
import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.Chamada;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaAutorizacoes;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.ChamadaServico;
import br.com.ajudanois.ajudanois.dominio.sala.chamada.FormaRegistro;
import br.com.ajudanois.ajudanois.dominio.sala.postagem.PostagemIdentificador;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

/**
 * F11 - Registro de presença. A chamada é aberta pelos dados do formulário ({@link DadosAbertura}):
 * a data, o link, quem abriu e as presenças são do sistema e mudam só pelas ações próprias.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "sala/chamada")
public class ChamadaControlador extends AgregadoControladorAbstrato<ChamadaIdentificador, Chamada,
		ChamadaAutorizacoes, ChamadaProjecao, ChamadaConsulta> {
	/** Formulário de abertura; sem tempo limite, a chamada fica aberta até alguém encerrar (RN006). */
	public record DadosAbertura(String sala, String titulo, FormaRegistro forma, @Nullable Integer limiteHoras,
			@Nullable String aula) {
	}

	public record DadosEdicao(String titulo) {
	}

	public record PedidoAluno(String aluno) {
	}

	public record PedidoPresenca(String codigo) {
	}

	public record Identificador(ChamadaIdentificador identificador) {
	}

	private final ChamadaServico servico;
	private final ChamadaAplicacaoServico servicoAplicacao;

	public ChamadaControlador(ChamadaServico servico, ChamadaAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);
		this.servico = Objects.requireNonNull(servico);
		this.servicoAplicacao = Objects.requireNonNull(servicoAplicacao);
	}

	@GetMapping("abertura")
	public AberturaChamada abertura(@RequestParam SalaIdentificador sala) {
		return servicoAplicacao.abertura(Objects.requireNonNull(sala));
	}

	@PostMapping("abrir")
	public Identificador abrir(@RequestBody DadosAbertura dados) {
		Objects.requireNonNull(dados);
		var chamada = servico.abrir(new SalaIdentificador(dados.sala()), dados.titulo(), dados.forma(),
				Optional.ofNullable(dados.limiteHoras()),
				Optional.ofNullable(dados.aula()).filter(aula -> !aula.isBlank()).map(PostagemIdentificador::new));
		return new Identificador(chamada.getIdentificador().orElseThrow());
	}

	/** Chamadas no mural da sala (RN013). */
	@GetMapping("mural")
	public List<ChamadaNoMural> mural(@RequestParam SalaIdentificador sala) {
		return servicoAplicacao.mural(Objects.requireNonNull(sala));
	}

	@GetMapping("{identificador}/visualizacao")
	public ChamadaDetalhes visualizacao(@PathVariable ChamadaIdentificador identificador) {
		return servicoAplicacao.visualizar(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/editar")
	public void editar(@PathVariable ChamadaIdentificador identificador, @RequestBody DadosEdicao dados) {
		servico.editar(Objects.requireNonNull(identificador), Objects.requireNonNull(dados).titulo());
	}

	@PostMapping("{identificador}/marcar")
	public void marcar(@PathVariable ChamadaIdentificador identificador, @RequestBody PedidoAluno pedido) {
		servico.marcarManualmente(Objects.requireNonNull(identificador),
				new Email(Objects.requireNonNull(pedido).aluno()));
	}

	@PostMapping("{identificador}/retirar")
	public void retirar(@PathVariable ChamadaIdentificador identificador, @RequestBody PedidoAluno pedido) {
		servico.retirarPresenca(Objects.requireNonNull(identificador),
				new Email(Objects.requireNonNull(pedido).aluno()));
	}

	@PostMapping("{identificador}/encerrar")
	public void encerrar(@PathVariable ChamadaIdentificador identificador) {
		servico.encerrar(Objects.requireNonNull(identificador));
	}

	@PostMapping("{identificador}/cancelar")
	public void cancelar(@PathVariable ChamadaIdentificador identificador) {
		servico.cancelar(Objects.requireNonNull(identificador));
	}

	@GetMapping("presenca")
	public PresencaPeloLink presenca(@RequestParam String codigo) {
		return servicoAplicacao.presencaPeloLink(Objects.requireNonNull(codigo));
	}

	@PostMapping("marcar-presenca")
	public void marcarPresenca(@RequestBody PedidoPresenca pedido) {
		servico.marcarPeloLink(Objects.requireNonNull(pedido).codigo());
	}

	@GetMapping("frequencia")
	public FrequenciaSala frequencia(@RequestParam SalaIdentificador sala) {
		return servicoAplicacao.frequencia(Objects.requireNonNull(sala));
	}

	@GetMapping("minha-presenca")
	public PresencaNaSala minhaPresenca(@RequestParam SalaIdentificador sala) {
		return servicoAplicacao.minhaPresenca(Objects.requireNonNull(sala));
	}

	@GetMapping("painel")
	public List<PresencaNaSala> painel() {
		return servicoAplicacao.painel();
	}
}

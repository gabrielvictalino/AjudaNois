package br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.spi;

import java.time.LocalDateTime;
import java.util.List;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.administrativo.sala.SalaIdentificador;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsa;
import br.com.ajudanois.ajudanois.dominio.sala.avaliacaoavulsa.AvaliacaoAvulsaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

/**
 * Repositório das avaliações avulsas. Só os serviços de domínio leem o autor; quem lê recebe as
 * avaliações pelo proxy anônimo (RN008).
 */
public interface IAvaliacaoAvulsaRepositorio
		extends IAgregadoRepositorio<AvaliacaoAvulsaIdentificador, AvaliacaoAvulsa> {
	/** RN003: se o aluno enviou, na sala, uma avaliação avulsa a partir do momento informado. */
	boolean existeDoAutorNaSalaDesde(Email autor, SalaIdentificador sala, LocalDateTime desde);

	/** RN009: as avaliações avulsas da sala, inclusive as excluídas, da mais recente para a mais antiga. */
	List<AvaliacaoAvulsa> daSala(SalaIdentificador sala);

	/** As salas que têm alguma avaliação avulsa, para a leitura da coordenação (RN009). */
	List<SalaIdentificador> salasAvaliadas();

	/** RN011: as avaliações avulsas do aluno que ele não ocultou. */
	List<AvaliacaoAvulsa> visiveisAoAutor(Email autor);
}

package br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi;

import java.util.List;

import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.Inscricao;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.InscricaoIdentificador;
import br.com.ajudanois.ajudanois.dominio.selecao.processoseletivo.ProcessoSeletivoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IInscricaoRepositorio extends IAgregadoRepositorio<InscricaoIdentificador, Inscricao> {
	/** F02, RN005: o processo já recebeu alguma inscrição, mesmo cancelada. */
	boolean existeDoProcesso(ProcessoSeletivoIdentificador processo);

	/** F02, RN004 e RN009: inscrições do processo que não foram canceladas. */
	boolean existeCandidatoDoProcesso(ProcessoSeletivoIdentificador processo);

	/** F02, RN010 e RN015: candidatos do processo (inscrições não canceladas), na ordem de inscrição. */
	List<Inscricao> candidatosDoProcesso(ProcessoSeletivoIdentificador processo);
}

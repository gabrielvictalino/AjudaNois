package br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi;

import java.util.List;
import java.util.Optional;

import br.com.ajudanois.ajudanois.dominio.Email;
import br.com.ajudanois.ajudanois.dominio.selecao.inscricao.ArquivoResposta;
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

	/** F03, RN008 e RN014: a inscrição do aluno no processo, mesmo cancelada; há no máximo uma. */
	Optional<Inscricao> doAlunoNoProcesso(ProcessoSeletivoIdentificador processo, Email aluno);

	/** F03, RN007 a RN009: todas as inscrições do aluno, da mais recente para a mais antiga. */
	List<Inscricao> doAluno(Email aluno);

	/** F03, RN011: guarda os PDFs enviados na inscrição, no lugar dos que ela tinha. */
	void guardarArquivos(InscricaoIdentificador inscricao, List<ArquivoResposta> arquivos);

	/** F03, RN011 e F02, RN010: o PDF enviado na resposta à pergunta de número dado. */
	Optional<ArquivoResposta> buscarArquivo(InscricaoIdentificador inscricao, int pergunta);
}

package br.com.ajudanois.ajudanois.dominio.selecao.inscricao.spi;

import java.util.Optional;

/** As horas complementares que uma monitoria vale agora, na configuração dos certificados (F08, RN003). */
public interface IHorasMonitoria {
	/** Vazio quando a configuração ainda não existe. */
	Optional<Integer> vigentes();
}

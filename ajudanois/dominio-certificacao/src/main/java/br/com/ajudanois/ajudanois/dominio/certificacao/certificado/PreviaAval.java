package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

/**
 * RN007: o que quem dá o aval vê antes de decidir: as horas que o certificado vai receber e quantas
 * monitorias com horas o aluno já usou, do limite.
 */
public record PreviaAval(int horasPrevistas, int monitoriasComHorasUsadas, int limiteMonitorias) {
}

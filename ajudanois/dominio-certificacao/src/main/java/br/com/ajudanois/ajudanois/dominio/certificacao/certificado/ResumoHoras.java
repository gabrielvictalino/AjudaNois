package br.com.ajudanois.ajudanois.dominio.certificacao.certificado;

/** RN013: quantas monitorias com horas o aluno já usou ("1 de 2") e o total de horas obtidas. */
public record ResumoHoras(int monitoriasComHorasUsadas, int limiteMonitorias, int totalHoras) {
}

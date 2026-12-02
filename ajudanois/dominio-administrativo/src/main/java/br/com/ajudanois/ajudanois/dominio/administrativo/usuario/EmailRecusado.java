package br.com.ajudanois.ajudanois.dominio.administrativo.usuario;

/** E-mail que não foi autorizado, com o motivo (F09, RN002). */
public record EmailRecusado(String email, String motivo) {
}

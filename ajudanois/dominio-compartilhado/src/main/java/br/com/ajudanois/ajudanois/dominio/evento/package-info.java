/**
 * Eventos de domínio (padrão Observer): uma funcionalidade publica um evento pelo
 * {@link br.com.ajudanois.ajudanois.dominio.evento.IPublicadorEventos} sem saber quem é avisado, e
 * cada {@link br.com.ajudanois.ajudanois.dominio.evento.IOuvinteEvento} registrado recebe os
 * eventos do tipo que observa. Nada aqui depende do Spring.
 */
@org.jspecify.annotations.NullMarked
package br.com.ajudanois.ajudanois.dominio.evento;

import type { RouteObject } from 'react-router';
import { CaixaSaida } from './CaixaSaida';
import { DetalhesNotificacao } from './DetalhesNotificacao';
import { PreferenciasNotificacao } from './PreferenciasNotificacao';

/** Rotas do EX01 - Notificações por e-mail. */
export const rotasNotificacao: RouteObject[] = [
  { path: 'comunicacao/notificacoes/preferencias', element: <PreferenciasNotificacao /> },
  { path: 'comunicacao/notificacoes/caixa-de-saida', element: <CaixaSaida /> },
  { path: 'comunicacao/notificacoes/caixa-de-saida/:id', element: <DetalhesNotificacao /> },
];

import { useSuspenseQuery } from '@tanstack/react-query';
import { consultaTipos, type TipoSistema } from './api';

/** Nome e cores do tipo do sistema (F01), para os cartões que outras funcionalidades põem no mural. */
export function useTipoSistema(sistema: TipoSistema, nomePadrao: string) {
  const { data: tipos } = useSuspenseQuery(consultaTipos());
  const tipo = tipos.find((opcao) => opcao.sistema === sistema);
  return {
    nome: tipo?.nome ?? nomePadrao,
    cor: tipo?.cor ?? '#6c757d',
    corTexto: tipo?.corTexto ?? '#ffffff',
  };
}

import type { TipoSistema } from './api';
import { useTipoSistema } from './useTipoSistema';

interface Props {
  sistema: TipoSistema;
  nomePadrao: string;
}

/** Etiqueta com o nome e a cor do tipo do sistema (F01), como a das postagens do mural. */
export function EtiquetaTipoSistema({ sistema, nomePadrao }: Props) {
  const tipo = useTipoSistema(sistema, nomePadrao);
  return (
    <span
      className="badge fw-normal"
      style={{ backgroundColor: tipo.cor, color: tipo.corTexto }}
      data-testid="etiqueta-postagem"
    >
      {tipo.nome}
    </span>
  );
}

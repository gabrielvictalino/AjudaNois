import { formatarMomento, type Mensagem, type TipoConversa } from './api';

/** RN009: na individual, "Lida"; no chat e nos comentários, quantos leram e quem são. */
export function Leituras({ mensagem, tipo }: { mensagem: Mensagem; tipo: TipoConversa }) {
  if (!mensagem.minha || mensagem.situacao !== 'VISIVEL') return null;
  if (tipo === 'INDIVIDUAL') {
    return <span className="ms-2">{mensagem.leituras.length > 0 ? '✓✓ Lida' : '✓ Enviada'}</span>;
  }
  if (mensagem.leituras.length === 0) return <span className="ms-2">Ninguém leu ainda</span>;
  return (
    <span
      className="ms-2"
      title={mensagem.leituras
        .map((l) => `${l.leitor.nome} às ${formatarMomento(l.lidaEm)}`)
        .join('\n')}
    >
      Lida por {mensagem.leituras.length}: {mensagem.leituras.map((l) => l.leitor.nome).join(', ')}
    </span>
  );
}

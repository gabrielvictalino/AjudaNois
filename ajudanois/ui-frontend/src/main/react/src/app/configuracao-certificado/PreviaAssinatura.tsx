import type { Assinatura } from './api';
import { enderecoImagem } from './api';

/** RN001: como a assinatura aparece no certificado; sem imagem, o nome escrito. */
export function PreviaAssinatura({ assinatura }: { assinatura: Assinatura }) {
  return (
    <div className="border rounded p-4 text-center bg-body-tertiary" style={{ maxWidth: '24rem' }}>
      {assinatura.imagem ? (
        <img
          src={enderecoImagem(assinatura.imagem)}
          alt={`Assinatura de ${assinatura.nome}`}
          style={{ maxHeight: '4rem', maxWidth: '100%' }}
        />
      ) : (
        <div className="fst-italic fs-5">{assinatura.nome}</div>
      )}
      <hr className="my-2" />
      <div className="fw-semibold">{assinatura.nome}</div>
      <div className="text-secondary small">{assinatura.cargo}</div>
    </div>
  );
}

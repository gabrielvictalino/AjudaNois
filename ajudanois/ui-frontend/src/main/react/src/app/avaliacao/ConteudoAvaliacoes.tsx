import { Card } from 'react-bootstrap';
import { Link } from 'react-router';
import { caminhoPostar, type AvaliacoesLidas } from './api';
import { CartaoAvaliacao } from './CartaoAvaliacao';
import { CartaoPostada } from './CartaoPostada';

interface Props {
  dados: AvaliacoesLidas;
  comSala?: boolean;
}

/** As avaliações postadas (com médias) e as avulsas, para quem lê. */
export function ConteudoAvaliacoes({ dados, comSala = false }: Props) {
  return (
    <div>
      <section className="mb-4">
        <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
          <h2 className="h5 mb-0">Avaliações postadas pelo professor</h2>
          {dados.podePostar && dados.sala && (
            <Link to={caminhoPostar(dados.sala)} className="btn btn-primary">
              Postar avaliação
            </Link>
          )}
        </div>
        {dados.postadas.length === 0 ? (
          <Card body className="text-secondary shadow-sm">
            {comSala ? 'Nenhuma sala tem avaliação postada.' : 'O professor ainda não postou a avaliação desta sala.'}
          </Card>
        ) : (
          dados.postadas.map((postada) => (
            <CartaoPostada key={postada.identificador} postada={postada} comSala={comSala} />
          ))
        )}
      </section>
      <section>
        <h2 className="h5 mb-3">Avaliações avulsas ({dados.avulsas.length})</h2>
        {dados.avulsas.length === 0 ? (
          <Card body className="text-secondary shadow-sm">
            Nenhuma avaliação avulsa ainda.
          </Card>
        ) : (
          dados.avulsas.map((avaliacao) => (
            <CartaoAvaliacao
              key={`${avaliacao.sala}-${avaliacao.enviadaEm}-${avaliacao.monitor.email}`}
              avaliacao={avaliacao}
              comSala={comSala}
            />
          ))
        )}
      </section>
    </div>
  );
}

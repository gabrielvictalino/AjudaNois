import { ListGroup } from 'react-bootstrap';
import { caminhoArquivo, deMarcar, formatarTamanho, type RespostaDetalhe } from './api';

/** A resposta do aluno a uma questão; o gabarito aparece só para quem gerencia (vem vazio ao aluno). */
export function RespostaEntregue({ entrega, resposta }: { entrega: string; resposta: RespostaDetalhe }) {
  if (deMarcar(resposta.tipo)) {
    const comGabarito = resposta.gabarito.length > 0;
    return (
      <ListGroup>
        {resposta.opcoes.map((opcao, indice) => {
          const marcada = resposta.marcadas.includes(indice);
          const correta = resposta.gabarito.includes(indice);
          return (
            <ListGroup.Item
              key={indice}
              variant={comGabarito && correta ? 'success' : marcada && comGabarito ? 'danger' : undefined}
            >
              <span aria-hidden="true" className="me-2">
                {marcada ? '☑' : '☐'}
              </span>
              {opcao}
              {marcada && <span className="small ms-2">(marcada)</span>}
              {comGabarito && correta && <span className="small ms-2">(correta)</span>}
            </ListGroup.Item>
          );
        })}
      </ListGroup>
    );
  }
  if (resposta.tipo === 'ENVIO_PDF') {
    return resposta.arquivoNome ? (
      <a href={caminhoArquivo(entrega, resposta.numero)} target="_blank" rel="noreferrer">
        {resposta.arquivoNome}
        {resposta.arquivoTamanho !== null && ` (${formatarTamanho(resposta.arquivoTamanho)})`}
      </a>
    ) : (
      <span className="text-secondary">Sem arquivo.</span>
    );
  }
  return (
    <p className="border rounded p-2 mb-0 bg-light" style={{ whiteSpace: 'pre-wrap' }}>
      {resposta.texto}
    </p>
  );
}

import { useSuspenseQuery } from '@tanstack/react-query';
import { Card } from 'react-bootstrap';
import { Link } from 'react-router';
import { EtiquetaTipoSistema } from '../tipo-postagem/EtiquetaTipoSistema';
import { useTipoSistema } from '../tipo-postagem/useTipoSistema';
import { BadgeSituacaoChamada } from './BadgeSituacaoChamada';
import {
  caminhoChamada,
  caminhoPresencaPeloLink,
  consultaChamadasNoMural,
  formatarData,
} from './api';
import { ComentariosNoCartao, referenciaComentarios } from '../conversa/ComentariosNoCartao';

/**
 * Chamadas no mural da sala (F11, RN013): cada uma com a etiqueta e a cor do tipo "Chamada" (F01),
 * o título, a data e a situação, também depois de encerrada. Na chamada pelo link aberta, o aluno
 * vê o botão "Estou presente"; quem gerencia, o link para a página da chamada.
 */
export function ChamadasNoMural({ sala, aluno }: { sala: string; aluno: boolean }) {
  const { data: chamadas } = useSuspenseQuery(consultaChamadasNoMural(sala));
  const tipo = useTipoSistema('CHAMADA', 'Chamada');
  return (
    <>
      {chamadas.map((chamada) => (
        <Card
          key={chamada.identificador}
          className="shadow-sm mb-3"
          style={{ borderLeft: `4px solid ${tipo.cor}` }}
          data-testid="chamada-no-mural"
        >
          <Card.Body className="d-flex flex-wrap align-items-center justify-content-between gap-2">
            <div>
              <div className="d-flex flex-wrap align-items-center gap-2 mb-1">
                <EtiquetaTipoSistema sistema="CHAMADA" nomePadrao="Chamada" />
                <BadgeSituacaoChamada situacao={chamada.situacao} />
                {aluno && chamada.presente && (
                  <span className="small text-success">✓ Presente</span>
                )}
              </div>
              {aluno ? (
                <span className="h5 d-block mb-1">{chamada.titulo}</span>
              ) : (
                <Link to={caminhoChamada(chamada.identificador)} className="h5 d-block mb-1">
                  {chamada.titulo}
                </Link>
              )}
              <span className="small text-secondary">{formatarData(chamada.dia)}</span>
            </div>
            {chamada.codigo && (
              <Link to={caminhoPresencaPeloLink(chamada.codigo)} className="btn btn-primary btn-sm">
                Estou presente
              </Link>
            )}
          </Card.Body>
          <ComentariosNoCartao
            sala={sala}
            postagem={referenciaComentarios.chamada(chamada.identificador)}
          />
        </Card>
      ))}
    </>
  );
}

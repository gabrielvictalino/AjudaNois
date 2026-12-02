import { Alert, Card } from 'react-bootstrap';
import { Link, useSearchParams } from 'react-router';
import { FUNCIONALIDADES } from '../navegacao';
import { AbasSala } from '../sala/AbasSala';

interface Props {
  titulo: string;
  funcionalidade: string;
}

/**
 * Página de uma funcionalidade que ainda não foi programada. Tem URL própria, para que os botões do
 * site já levem ao lugar certo; quando a funcionalidade for feita, a rota passa a carregar as telas
 * reais.
 */
export function EmConstrucao({ titulo, funcionalidade }: Props) {
  const [parametros] = useSearchParams();
  const sala = parametros.get('sala');
  const dados = FUNCIONALIDADES[funcionalidade];

  return (
    <div>
      {sala && <AbasSala sala={sala} />}
      <h1 className="h3 mb-1">{titulo}</h1>
      <p className="text-secondary mb-4">
        {dados.codigo} · {dados.nome}
      </p>
      <Card className="shadow-sm" style={{ maxWidth: '44rem' }}>
        <Card.Body>
          <Alert variant="warning" className="mb-3">
            Página em construção. Ela será programada na fase {dados.fase} do planejamento.
          </Alert>
          <p className="mb-2">{dados.resumo}</p>
          <p className="text-secondary small mb-0">
            Responsável pela funcionalidade: {dados.responsavel}. As regras estão no arquivo
            funcionalidades_oficiais.md.
          </p>
        </Card.Body>
      </Card>
      <Link to="/inicio" className="btn btn-outline-secondary mt-4">
        Voltar ao início
      </Link>
    </div>
  );
}

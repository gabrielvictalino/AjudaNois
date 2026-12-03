import { Card, Col, Row } from 'react-bootstrap';
import { Link } from 'react-router';
import { useAutenticacao } from '../../d5';
import { usePaginaVisivel } from '../layout/usePaginaVisivel';
import { FUNCIONALIDADES, MENU, NOMES_PAPEIS, papeisDe } from '../navegacao';

/** Página inicial: atalhos para as mesmas páginas do menu lateral. */
export function Inicio() {
  const { usuario, autorizacoes } = useAutenticacao();
  const papeis = papeisDe(autorizacoes);
  // Os mesmos itens do menu: cada pessoa vê só o que pode alterar.
  const visivel = usePaginaVisivel();
  const atalhos = MENU.flatMap((secao) => secao.paginas).filter(visivel);

  return (
    <div>
      <h1 className="h3 mb-1">Olá!</h1>
      <p className="text-secondary mb-4">
        Você entrou como <strong>{usuario}</strong>
        {papeis.length > 0 && <> ({papeis.map((papel) => NOMES_PAPEIS[papel]).join(', ')})</>}.
      </p>
      <Row xs={1} sm={2} xl={3} className="g-3">
        {atalhos.map((pagina) => (
          <Col key={pagina.caminho}>
            <Card as={Link} to={pagina.caminho} className="cartao-atalho h-100 shadow-sm">
              <Card.Body>
                <Card.Title className="h6 mb-1">{pagina.rotulo}</Card.Title>
                <Card.Text className="small text-secondary mb-0">
                  {FUNCIONALIDADES[pagina.funcionalidade].resumo}
                </Card.Text>
              </Card.Body>
            </Card>
          </Col>
        ))}
      </Row>
    </div>
  );
}

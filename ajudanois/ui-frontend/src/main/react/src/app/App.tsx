import { useState } from 'react';
import { Badge, Button, Offcanvas } from 'react-bootstrap';
import { Link, Outlet, useNavigate } from 'react-router';
import { NotificacoesProvider, sair, useAutenticacao } from '../d5';
import { Notificacoes } from '../d5/bootstrap/Notificacoes';
import { ReautenticacaoProvider } from '../d5/bootstrap/ReautenticacaoProvider';
import './App.css';
import { FaixaFuncionalidade } from './layout/FaixaFuncionalidade';
import { MenuLateral } from './layout/MenuLateral';
import { NOMES_PAPEIS, papeisDe } from './navegacao';

export function App() {
  const { autenticado, usuario, autorizacoes } = useAutenticacao();
  const navegar = useNavigate();
  const [menuAberto, setMenuAberto] = useState(false);
  const papeis = papeisDe(autorizacoes);

  async function aoSair() {
    await sair();
    navegar('/login');
  }

  return (
    <NotificacoesProvider>
      <ReautenticacaoProvider>
        <header className="navbar navbar-dark bg-dark shadow-sm px-3">
          <div className="d-flex align-items-center gap-2">
            {autenticado && (
              <Button
                variant="outline-light"
                size="sm"
                className="d-lg-none"
                onClick={() => setMenuAberto(true)}
                aria-controls="menu-principal"
              >
                Menu
              </Button>
            )}
            <Link className="navbar-brand fw-bold" to="/">
              AjudaNois
            </Link>
          </div>
          {autenticado && (
            <div className="d-flex align-items-center gap-2 text-light small">
              <span className="d-none d-sm-inline">{usuario}</span>
              {papeis.map((papel) => (
                <Badge key={papel} bg="secondary">
                  {NOMES_PAPEIS[papel]}
                </Badge>
              ))}
              <Button variant="link" size="sm" className="text-light" onClick={aoSair}>
                Sair
              </Button>
            </div>
          )}
        </header>
        <Notificacoes />
        {autenticado ? (
          <div className="layout">
            <Offcanvas
              id="menu-principal"
              show={menuAberto}
              onHide={() => setMenuAberto(false)}
              responsive="lg"
              className="layout-menu"
            >
              <Offcanvas.Header closeButton>
                <Offcanvas.Title>AjudaNois</Offcanvas.Title>
              </Offcanvas.Header>
              <Offcanvas.Body className="p-3">
                <MenuLateral aoNavegar={() => setMenuAberto(false)} />
              </Offcanvas.Body>
            </Offcanvas>
            <main className="layout-conteudo">
              <FaixaFuncionalidade />
              <Outlet />
            </main>
          </div>
        ) : (
          <main className="container py-3">
            <FaixaFuncionalidade />
            <Outlet />
          </main>
        )}
      </ReautenticacaoProvider>
    </NotificacoesProvider>
  );
}

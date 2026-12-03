import '@testing-library/jest-dom/vitest';
import { configure } from '@testing-library/react';

// Com todos os testes rodando em paralelo, as páginas com várias consultas podem levar mais de 1 s
// para aparecer; 3 s evita falhas por tempo sem esconder erros de verdade.
configure({ asyncUtilTimeout: 3000 });

// O jsdom não implementa matchMedia, usado pelo Offcanvas responsivo do menu lateral.
if (!window.matchMedia) {
  window.matchMedia = (query: string) => ({
    matches: false,
    media: query,
    onchange: null,
    addListener: () => undefined,
    removeListener: () => undefined,
    addEventListener: () => undefined,
    removeEventListener: () => undefined,
    dispatchEvent: () => false,
  });
}

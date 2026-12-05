import { fireEvent, render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { camposVazios, FormularioAtividade } from './FormularioAtividade';

it('mantém o prazo final editável após o bloqueio da penalidade por atraso', () => {
  const inicial = camposVazios();
  inicial.aceita = 'sim';
  inicial.prazoFinal = '2027-06-12T18:00';
  render(
    <MemoryRouter>
      <FormularioAtividade inicial={inicial} regrasBloqueadas questoesBloqueadas
        cancelar="/" enviando={false} onEnviar={() => {}} rotuloEnviar="Salvar" />
    </MemoryRouter>,
  );
  expect(screen.getByLabelText('Aceitar entrega atrasada')).toBeDisabled();
  const prazo = screen.getByLabelText('Prazo final para atrasadas (opcional)');
  expect(prazo).toBeEnabled();
  fireEvent.change(prazo, { target: { value: '2027-06-14T18:00' } });
  expect(prazo).toHaveValue('2027-06-14T18:00');
  fireEvent.change(prazo, { target: { value: '' } });
  expect(prazo).toHaveValue('');
});

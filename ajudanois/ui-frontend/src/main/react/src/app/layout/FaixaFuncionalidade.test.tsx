import { funcionalidadeDoCaminho } from '../navegacao';

describe('Funcionalidade de cada tela', () => {
  it.each([
    ['/sala/postagem/inclusao', 'F06'],
    ['/sala/tipo-postagem/pesquisa', 'F01'],
    ['/administrativo/sala/3/visualizacao', 'F04'],
    ['/administrativo/usuario/inclusao', 'F09'],
    ['/administrativo/usuario/2/materias', 'F10'],
    ['/primeiro-acesso', 'F09'],
  ])('%s pertence à %s', (caminho, codigo) => {
    expect(funcionalidadeDoCaminho(caminho)?.codigo).toBe(codigo);
  });

  it('o Início não pertence a nenhuma', () => {
    expect(funcionalidadeDoCaminho('/inicio')).toBeUndefined();
  });
});

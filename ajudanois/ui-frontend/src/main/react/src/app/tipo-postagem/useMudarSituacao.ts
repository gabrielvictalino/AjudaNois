import { useMutation, useQueryClient } from '@tanstack/react-query';
import { mensagemErro, useNotificacoes } from '../../d5';
import { chaveTiposPostagem, desativarTipo, reativarTipo } from './api';

interface Pedido {
  identificador: string;
  nome: string;
  ativar: boolean;
}

/** Desativa ou reativa um tipo (RN007) e atualiza as listas. */
export function useMudarSituacao() {
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();

  return useMutation({
    mutationFn: ({ identificador, ativar }: Pedido) =>
      ativar ? reativarTipo(identificador) : desativarTipo(identificador),
    onSuccess: (_resultado, { nome, ativar }) => {
      publicar('sucesso', `Tipo "${nome}" ${ativar ? 'reativado' : 'desativado'}.`);
      return clienteConsultas.invalidateQueries({ queryKey: chaveTiposPostagem });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
}

import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { chaveProcessos } from './api';

/**
 * Executa uma ação do processo, avisa e atualiza as consultas. Com `destino`, vai para a página
 * que ele devolver depois do sucesso.
 */
export function useAcao<T, R = unknown>(
  acao: (valor: T) => Promise<R>,
  mensagem: string,
  destino?: (resultado: R) => string,
) {
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  return useMutation({
    mutationFn: acao,
    onSuccess: async (resultado) => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveProcessos });
      publicar('sucesso', mensagem);
      if (destino) navegar(destino(resultado));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
}

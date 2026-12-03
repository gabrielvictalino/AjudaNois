import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { chaveRelatorios } from './api';

/** Executa a ação, avisa e leva a pessoa ao destino; em erro, mostra a mensagem do backend. */
export function useSalvarRelatorio<T>(
  acao: (dados: T) => Promise<unknown>,
  mensagem: string,
  destino: string,
) {
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  return useMutation({
    mutationFn: acao,
    onSuccess: async () => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveRelatorios });
      publicar('sucesso', mensagem);
      navegar(destino);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
}

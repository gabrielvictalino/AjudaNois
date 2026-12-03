import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { chaveCertificados } from './api';

/**
 * Executa a ação, avisa e leva a pessoa ao destino (o resultado da ação pode escolher o destino);
 * em erro, mostra a mensagem do backend.
 */
export function useAcaoCertificado<T, R = unknown>(
  acao: (dados: T) => Promise<R>,
  mensagem: string,
  destino: string | ((resultado: R) => string),
) {
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  return useMutation({
    mutationFn: acao,
    onSuccess: async (resultado) => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveCertificados });
      publicar('sucesso', mensagem);
      navegar(typeof destino === 'string' ? destino : destino(resultado));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
}

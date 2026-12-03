import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { CAMINHO_CONFIGURACOES, chaveConfiguracoes } from './api';

/** Salva, avisa e volta às configurações; em erro, mostra a mensagem do backend. */
export function useSalvarConfiguracao<T>(acao: (dados: T) => Promise<unknown>, mensagem: string) {
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  return useMutation({
    mutationFn: acao,
    onSuccess: async () => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveConfiguracoes });
      publicar('sucesso', mensagem);
      navegar(CAMINHO_CONFIGURACOES);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
}

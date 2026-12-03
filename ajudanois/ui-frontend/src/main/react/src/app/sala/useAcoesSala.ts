import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { arquivarSala, CAMINHO_SALAS, chaveSalas, restaurarSala, sairDaSala } from './api';

interface Pedido {
  identificador: string;
  nome: string;
}

/** Arquivar, desarquivar (RN011), restaurar (RN012) e sair da sala (RN010), cada um com o aviso. */
export function useAcoesSala() {
  const clienteConsultas = useQueryClient();
  const navegar = useNavigate();
  const { publicar } = useNotificacoes();
  const atualizar = () => clienteConsultas.invalidateQueries({ queryKey: chaveSalas });
  const erro = (falha: unknown) => publicar('erro', mensagemErro(falha));

  const arquivar = useMutation({
    mutationFn: ({ identificador, arquivar }: Pedido & { arquivar: boolean }) =>
      arquivarSala(identificador, arquivar),
    onSuccess: (_r, { nome, arquivar }) => {
      publicar('sucesso', `Sala ${nome} ${arquivar ? 'arquivada' : 'desarquivada'}.`);
      return atualizar();
    },
    onError: erro,
  });

  const restaurar = useMutation({
    mutationFn: ({ identificador }: Pedido) => restaurarSala(identificador),
    onSuccess: (_r, { nome }) => {
      publicar('sucesso', `Sala ${nome} restaurada.`);
      return atualizar();
    },
    onError: erro,
  });

  const sair = useMutation({
    mutationFn: ({ identificador }: Pedido) => sairDaSala(identificador),
    onSuccess: async (_r, { nome }) => {
      publicar('sucesso', `Você saiu da sala ${nome}.`, 1);
      navegar(CAMINHO_SALAS);
      clienteConsultas.removeQueries({ queryKey: [...chaveSalas, 'sala'] });
      await atualizar();
    },
    onError: erro,
  });

  return {
    pendente: arquivar.isPending || restaurar.isPending || sair.isPending,
    arquivar: (pedido: Pedido, arquivarSala: boolean) => {
      const verbo = arquivarSala ? 'arquivar' : 'desarquivar';
      if (window.confirm(`Tem certeza que quer ${verbo} a sala ${pedido.nome}?`)) {
        arquivar.mutate({ ...pedido, arquivar: arquivarSala });
      }
    },
    restaurar: (pedido: Pedido) => {
      if (window.confirm(`Tem certeza que quer restaurar a sala ${pedido.nome}?`)) {
        restaurar.mutate(pedido);
      }
    },
    sair: (pedido: Pedido) => {
      if (
        window.confirm(
          `Tem certeza que quer sair da sala ${pedido.nome}? Seu histórico fica guardado e volta se você entrar de novo.`,
        )
      ) {
        sair.mutate(pedido);
      }
    },
  };
}

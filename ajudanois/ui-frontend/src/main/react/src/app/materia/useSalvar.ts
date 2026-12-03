import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { CAMINHO_MATERIAS, chaveMaterias, type Materia } from './api';

/** Salva, avisa e volta para a lista. */
export function useSalvar(acao: (materia: Materia) => Promise<unknown>, mensagem: string) {
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  return useMutation({
    mutationFn: acao,
    onSuccess: async () => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveMaterias });
      publicar('sucesso', mensagem);
      navegar(CAMINHO_MATERIAS);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
}

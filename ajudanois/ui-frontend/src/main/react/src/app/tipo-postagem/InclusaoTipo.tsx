import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { useNavigate } from 'react-router';
import { clienteConsultas as cliente, mensagemErro, useNotificacoes } from '../../d5';
import {
  chaveTiposPostagem,
  consultaInclusaoTipo,
  consultaTipos,
  coresLivres,
  incluirTipo,
} from './api';
import { FormularioTipo, type DadosTipo } from './FormularioTipo';
import { CAMINHO_TIPOS, Voltar } from './Voltar';

export const loader = () =>
  Promise.all([
    cliente.ensureQueryData(consultaInclusaoTipo()),
    cliente.ensureQueryData(consultaTipos()),
  ]);

/** Criação de um tipo personalizado, que começa ativo. */
export function InclusaoTipo() {
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const { data: tipos } = useSuspenseQuery(consultaTipos());
  const coresUsadas = tipos.map((tipo) => tipo.cor);

  const incluir = useMutation({
    mutationFn: (dados: DadosTipo) =>
      incluirTipo({ nome: dados.nome, cor: dados.cor, descricao: dados.descricao || null }),
    onSuccess: async (_resultado, dados) => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveTiposPostagem });
      publicar('sucesso', `Tipo "${dados.nome.trim()}" criado.`, 1);
      navegar(CAMINHO_TIPOS);
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Novo tipo de postagem</h1>
      <p className="text-secondary mb-4">
        O tipo novo funciona como a postagem Extra, com título, texto e anexos, mas com nome e cor
        próprios.
      </p>
      <FormularioTipo
        inicial={{ nome: '', cor: coresLivres(coresUsadas)[0] ?? '', descricao: '' }}
        coresUsadas={coresUsadas}
        rotuloSalvar="Criar tipo"
        salvando={incluir.isPending}
        aoSalvar={(dados) => incluir.mutate(dados)}
      />
    </div>
  );
}

import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { useNavigate, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas as cliente, mensagemErro, useNotificacoes } from '../../d5';
import { alterarTipo, chaveTiposPostagem, consultaTipo, consultaTipos } from './api';
import { FormularioTipo, type DadosTipo } from './FormularioTipo';
import { CAMINHO_TIPOS, Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  Promise.all([
    cliente.ensureQueryData(consultaTipo(params['id']!)),
    cliente.ensureQueryData(consultaTipos()),
  ]);

/** Edição do nome, da cor e da descrição de um tipo personalizado (os do sistema são fixos, RN005). */
export function AlteracaoTipo() {
  const { id = '' } = useParams();
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const { data: tipo } = useSuspenseQuery(consultaTipo(id));
  const { data: tipos } = useSuspenseQuery(consultaTipos());

  const alterar = useMutation({
    mutationFn: (dados: DadosTipo) =>
      alterarTipo(id, {
        ...tipo,
        nome: dados.nome,
        cor: dados.cor,
        descricao: dados.descricao || null,
      }),
    onSuccess: async (_resultado, dados) => {
      publicar('sucesso', `Tipo "${dados.nome.trim()}" alterado.`, 1);
      navegar(CAMINHO_TIPOS);
      await clienteConsultas.invalidateQueries({ queryKey: chaveTiposPostagem });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Editar tipo de postagem</h1>
      <p className="text-secondary mb-4">
        A mudança de nome ou de cor aparece em todas as postagens do tipo, inclusive nas antigas.
      </p>
      <FormularioTipo
        coresUsadas={tipos.filter((outro) => outro.identificador !== id).map((outro) => outro.cor)}
        inicial={{ nome: tipo.nome, cor: tipo.cor, descricao: tipo.descricao ?? '' }}
        rotuloSalvar="Salvar alterações"
        salvando={alterar.isPending}
        aoSalvar={(dados) => alterar.mutate(dados)}
      />
    </div>
  );
}

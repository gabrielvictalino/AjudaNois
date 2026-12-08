import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { useNavigate, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas as cliente, mensagemErro, useNotificacoes } from '../../d5';
import { consultaTipos } from '../tipo-postagem/api';
import {
  alterarPostagem,
  caminhoPostagem,
  chavePostagens,
  consultaAlteracao,
  consultaPostagem,
} from './api';
import { FormularioPostagem, type CamposPostagem } from './FormularioPostagem';
import { VoltarMural } from './VoltarMural';

export const loader = ({ params }: LoaderFunctionArgs) =>
  Promise.all([
    cliente.ensureQueryData(consultaAlteracao(params['id']!)),
    cliente.ensureQueryData(consultaTipos()),
    cliente.ensureQueryData(consultaPostagem(params['id']!)),
  ]);

/** Edição da postagem pelo autor (RN011): o tipo não muda e a fixação usa a ação própria. */
export function AlteracaoPostagem() {
  const { id = '' } = useParams();
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const { data: recurso } = useSuspenseQuery(consultaAlteracao(id));
  const { data: visualizacao } = useSuspenseQuery(consultaPostagem(id));
  const postagem = recurso.agregado;
  const { data: todos } = useSuspenseQuery(consultaTipos());
  const doTipo = todos.find((tipo) => tipo.identificador === postagem.tipo);
  const resumo = visualizacao.postagem;
  const tipos = doTipo
    ? [doTipo]
    : [
        {
          identificador: postagem.tipo,
          nome: resumo.tipoNome,
          cor: resumo.tipoCor,
          corTexto: resumo.tipoCorTexto,
          descricao: null,
          ativo: false,
          sistema: postagem.modelo === 'EXTRA' ? null : postagem.modelo,
          doSistema: false,
        },
      ];

  const alterar = useMutation({
    mutationFn: (campos: CamposPostagem) =>
      alterarPostagem(id, {
        ...postagem,
        ...campos,
        fixada: postagem.fixada,
      }),
    onSuccess: async () => {
      await clienteConsultas.invalidateQueries({ queryKey: chavePostagens });
      publicar('sucesso', 'Postagem alterada.', 1);
      navegar(caminhoPostagem(id, 'visualizacao'));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <VoltarMural sala={postagem.sala} />
      <h1 className="h3 mb-1">Editar postagem</h1>
      <p className="text-secondary mb-4">A postagem passa a mostrar a data da edição.</p>
      <FormularioPostagem
        inicial={{
          tipo: postagem.tipo,
          titulo: postagem.titulo,
          texto: postagem.texto ?? '',
          link: postagem.link ?? '',
          aulaData: postagem.aula?.data ?? '',
          aulaHorario: postagem.aula?.horarioInicio.slice(0, 5) ?? '',
          aulaLink: postagem.aula?.linkExterno ?? '',
          unidade: postagem.unidade ?? '',
          fixado: postagem.fixada,
          arquivo: null,
          removerAnexo: false,
        }}
        tipos={tipos}
        tipoFixo
        anexoAtual={postagem.anexo}
        mostrarFixar={false}
        rotuloSalvar="Salvar alterações"
        salvando={alterar.isPending}
        cancelar={caminhoPostagem(id, 'visualizacao')}
        aoSalvar={(campos) => alterar.mutate(campos)}
        aoErro={(mensagem) => publicar('erro', mensagem)}
      />
    </div>
  );
}

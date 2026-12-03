import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { useNavigate, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import {
  clienteConsultas as cliente,
  mensagemErro,
  useAutenticacao,
  useNotificacoes,
} from '../../d5';
import { consultaSala } from '../sala/api';
import { consultaTipos } from '../tipo-postagem/api';
import {
  agoraLocal,
  caminhoMural,
  chavePostagens,
  incluirPostagem,
  MODELOS_RESERVADOS,
} from './api';
import { FormularioPostagem, type CamposPostagem } from './FormularioPostagem';
import { VoltarMural } from './VoltarMural';

export const loader = ({ request }: LoaderFunctionArgs) => {
  const sala = new URL(request.url).searchParams.get('sala') ?? '';
  return Promise.all([
    cliente.ensureQueryData(consultaSala(sala)),
    cliente.ensureQueryData(consultaTipos({ ativo: true })),
  ]);
};

/** Publicação de uma postagem no mural (F06), com os campos do tipo escolhido. */
export function InclusaoPostagem() {
  const [parametros] = useSearchParams();
  const salaId = parametros.get('sala') ?? '';
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const { usuario } = useAutenticacao();
  const { data: sala } = useSuspenseQuery(consultaSala(salaId));
  const { data: todos } = useSuspenseQuery(consultaTipos({ ativo: true }));
  const tipos = todos.filter((tipo) => !tipo.sistema || !MODELOS_RESERVADOS.includes(tipo.sistema));

  const incluir = useMutation({
    mutationFn: (campos: CamposPostagem) =>
      incluirPostagem({
        ...campos,
        sala: salaId,
        autor: usuario ?? '',
        publicadaEm: agoraLocal(),
      }),
    onSuccess: async (_resultado, campos) => {
      await clienteConsultas.invalidateQueries({ queryKey: chavePostagens });
      publicar('sucesso', `Postagem "${campos.titulo}" publicada.`, 1);
      navegar(caminhoMural(salaId));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <VoltarMural sala={salaId} />
      <h1 className="h3 mb-1">Nova postagem</h1>
      <p className="text-secondary mb-4">
        Publicada no mural de <strong>{sala.nome}</strong>. Cada tipo pede os seus campos.
      </p>
      <FormularioPostagem
        inicial={{
          tipo: tipos[0]?.identificador ?? '',
          titulo: '',
          texto: '',
          link: '',
          aulaData: '',
          aulaHorario: '',
          aulaLink: '',
          unidade: '',
          alcance: 'sala',
          destinatarios: [],
          urgente: false,
          fixado: false,
          arquivo: null,
          removerAnexo: false,
        }}
        tipos={tipos}
        tipoFixo={false}
        alunos={sala.alunos}
        anexoAtual={null}
        mostrarFixar
        rotuloSalvar="Publicar"
        salvando={incluir.isPending}
        cancelar={caminhoMural(salaId)}
        aoSalvar={(campos) => incluir.mutate(campos)}
        aoErro={(mensagem) => publicar('erro', mensagem)}
      />
    </div>
  );
}

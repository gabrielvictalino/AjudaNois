import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Alert } from 'react-bootstrap';
import { useNavigate, useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import {
  caminhoAtividade,
  caminhoAtividades,
  chaveAtividades,
  consultaAtividadesDaSala,
  publicarAtividade,
} from './api';
import { camposVazios, dadosDosCampos, FormularioAtividade } from './FormularioAtividade';
import { Voltar } from './Voltar';

export const loader = ({ request }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(
    consultaAtividadesDaSala(new URL(request.url).searchParams.get('sala') ?? ''),
  );

/** Publicação da atividade (RN001 a RN005, RN015 e RN016); os alunos são avisados por e-mail. */
export function InclusaoAtividade() {
  const [parametros] = useSearchParams();
  const sala = parametros.get('sala') ?? '';
  const { data } = useSuspenseQuery(consultaAtividadesDaSala(sala));
  const navegar = useNavigate();
  const consultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const publicacao = useMutation({
    mutationFn: (dados: ReturnType<typeof dadosDosCampos>) => publicarAtividade({ ...dados, sala }),
    onSuccess: async ({ identificador }) => {
      await consultas.invalidateQueries({ queryKey: chaveAtividades });
      publicar('sucesso', 'Atividade publicada. Os alunos foram avisados por e-mail.');
      navegar(caminhoAtividade(identificador));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <Voltar para={caminhoAtividades(sala)} rotulo="Atividades da sala" />
      <h1 className="h3 mb-1">Nova atividade</h1>
      <p className="text-secondary">{data.nomeSala}</p>
      {!data.podePublicar ? (
        <Alert variant="secondary">
          {data.gerencia
            ? 'A sala está arquivada: não é possível publicar atividades.'
            : 'Só o monitor, o professor da sala e a coordenação publicam atividades.'}
        </Alert>
      ) : (
        <FormularioAtividade
          inicial={camposVazios()}
          rotuloEnviar="Publicar atividade"
          cancelar={caminhoAtividades(sala)}
          enviando={publicacao.isPending}
          onEnviar={(campos) => publicacao.mutate(dadosDosCampos(campos))}
        />
      )}
    </div>
  );
}

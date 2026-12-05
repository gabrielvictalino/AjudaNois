import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { useNavigate, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import { caminhoAtividade, chaveAtividades, consultaEdicao, editarAtividade, type DadosAtividade } from './api';
import {
  camposDaAtividade,
  dadosDosCampos,
  FormularioAtividade,
  questoesDosCampos,
} from './FormularioAtividade';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  clienteConsultas.ensureQueryData(consultaEdicao(params['id']!));

/** Edição da atividade (RN009 e RN017): com entregas, as questões e as regras ficam travadas. */
export function AlteracaoAtividade() {
  const { id = '' } = useParams();
  const { data: edicao } = useSuspenseQuery(consultaEdicao(id));
  const navegar = useNavigate();
  const consultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const inicial = camposDaAtividade(edicao);
  const salvar = useMutation({
    mutationFn: (dados: DadosAtividade) => editarAtividade(id, dados),
    onSuccess: async () => {
      await consultas.invalidateQueries({ queryKey: chaveAtividades });
      publicar('sucesso', 'Atividade alterada.');
      navegar(caminhoAtividade(id));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <Voltar para={caminhoAtividade(id)} rotulo="Atividade" />
      <h1 className="h3 mb-1">Editar atividade</h1>
      <p className="text-secondary">{edicao.nomeSala}</p>
      <FormularioAtividade
        inicial={inicial}
        rotuloEnviar="Salvar alterações"
        cancelar={caminhoAtividade(id)}
        enviando={salvar.isPending}
        questoesBloqueadas={edicao.questoesBloqueadas}
        regrasBloqueadas={edicao.regrasBloqueadas}
        onEnviar={(campos) => {
          const dados = dadosDosCampos(campos);
          salvar.mutate({
            ...dados,
            prazo: campos.prazo === inicial.prazo ? edicao.prazo : dados.prazo,
            questoes: edicao.questoesBloqueadas ? questoesDosCampos(inicial) : dados.questoes,
            atraso: {
              ...(edicao.regrasBloqueadas ? edicao.atraso : dados.atraso),
              prazoFinal: (edicao.regrasBloqueadas || dados.atraso.aceita) && campos.prazoFinal === inicial.prazoFinal
                ? edicao.atraso.prazoFinal : (edicao.regrasBloqueadas ? campos.prazoFinal || null : dados.atraso.prazoFinal),
            },
          });
        }}
      />
    </div>
  );
}

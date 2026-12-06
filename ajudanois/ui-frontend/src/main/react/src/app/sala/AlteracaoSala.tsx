import { useMutation, useQueryClient, useSuspenseQuery } from '@tanstack/react-query';
import { Alert } from 'react-bootstrap';
import { useNavigate, useParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas as cliente, mensagemErro, useNotificacoes } from '../../d5';
import {
  caminhoSala,
  chaveSalas,
  consultaMateriasParaSala,
  consultaSala,
  editarSala,
  type DadosSala,
} from './api';
import { FormularioSala } from './FormularioSala';
import { Voltar } from './Voltar';

export const loader = ({ params }: LoaderFunctionArgs) =>
  Promise.all([
    cliente.ensureQueryData(consultaSala(params['id']!)),
    cliente.ensureQueryData(consultaMateriasParaSala),
  ]);

/** Edição da sala, por quem a gerencia (RN001). Arquivada é somente leitura (RN011). */
export function AlteracaoSala() {
  const { id = '' } = useParams();
  const sala = useSuspenseQuery(consultaSala(id));
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();

  const editar = useMutation({
    mutationFn: (dados: DadosSala) => editarSala(id, dados),
    onSuccess: async (_r, dados) => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveSalas });
      publicar('sucesso', `Sala "${dados.nome}" salva.`, 1);
      navegar(caminhoSala(id));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const dados = sala.data;
  return (
    <div>
      <Voltar para={caminhoSala(id)} rotulo={dados?.nome ?? 'Sala'} />
      <h1 className="h3 mb-4">Editar sala</h1>
      {dados && !dados.autorizacoes.alterar && (
        <Alert variant="warning" style={{ maxWidth: '42rem' }}>
          {dados.situacao === 'ARQUIVADA'
            ? 'A sala está arquivada e é somente para leitura. Desarquive para editar.'
            : 'Você não pode editar esta sala.'}
        </Alert>
      )}
      {dados?.autorizacoes.alterar && (
        <FormularioSala
          inicial={{
            nome: dados.nome,
            materia: dados.materia,
            descricao: dados.descricao ?? '',
            professores: dados.professores.map((pessoa) => pessoa.email),
            maximoMonitores: String(dados.maximoMonitores ?? 0),
          }}
          materiaAtual={{
            identificador: dados.materia,
            codigo: dados.materiaCodigo,
            nome: dados.materiaNome,
          }}
          professoresAtuais={dados.professores}
          materiaBloqueada={dados.materiaBloqueada ?? dados.monitores.length > 0}
          criacao={false}
          rotuloSalvar="Salvar"
          salvando={editar.isPending}
          cancelarPara={caminhoSala(id)}
          aoSalvar={(valores) => editar.mutate(valores)}
        />
      )}
    </div>
  );
}

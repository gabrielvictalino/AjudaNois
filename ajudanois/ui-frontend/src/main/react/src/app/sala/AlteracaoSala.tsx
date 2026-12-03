import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Spinner } from 'react-bootstrap';
import { useNavigate, useParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { caminhoSala, chaveSalas, consultaSala, editarSala, type DadosSala } from './api';
import { FormularioSala } from './FormularioSala';
import { Voltar } from './Voltar';

/** Edição da sala, por quem a gerencia (RN001). Arquivada é somente leitura (RN011). */
export function AlteracaoSala() {
  const { id = '' } = useParams();
  const sala = useQuery(consultaSala(id));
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

  // Com erro (por exemplo, outra pessoa entrou), não mostra o que estava guardado de antes.
  const dados = sala.isError ? undefined : sala.data;
  return (
    <div>
      <Voltar para={caminhoSala(id)} rotulo={dados?.nome ?? 'Sala'} />
      <h1 className="h3 mb-4">Editar sala</h1>
      {sala.isPending && <Spinner animation="border" role="status" />}
      {sala.isError && <Alert variant="danger">{mensagemErro(sala.error)}</Alert>}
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
          materiaAtual={{ identificador: dados.materia, codigo: dados.materiaCodigo, nome: dados.materiaNome }}
          professoresAtuais={dados.professores}
          materiaBloqueada={dados.monitores.length > 0}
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

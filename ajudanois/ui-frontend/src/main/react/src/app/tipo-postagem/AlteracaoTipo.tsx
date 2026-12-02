import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Spinner } from 'react-bootstrap';
import { useNavigate, useParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../d5';
import { alterarTipo, chaveTiposPostagem, consultaTipo } from './api';
import { FormularioTipo, type DadosTipo } from './FormularioTipo';
import { CAMINHO_TIPOS, Voltar } from './Voltar';

/** Edição do nome, da cor e da descrição; vale também para os tipos do sistema (RN005). */
export function AlteracaoTipo() {
  const { id = '' } = useParams();
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();
  const consulta = useQuery(consultaTipo(id));

  const alterar = useMutation({
    mutationFn: (dados: DadosTipo) =>
      alterarTipo(id, {
        ...consulta.data!,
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
      {consulta.isPending && <Spinner animation="border" role="status" />}
      {consulta.isError && <Alert variant="danger">{mensagemErro(consulta.error)}</Alert>}
      {consulta.data && (
        <FormularioTipo
          inicial={{
            nome: consulta.data.nome,
            cor: consulta.data.cor,
            descricao: consulta.data.descricao ?? '',
          }}
          rotuloSalvar="Salvar alterações"
          salvando={alterar.isPending}
          aoSalvar={(dados) => alterar.mutate(dados)}
        />
      )}
    </div>
  );
}

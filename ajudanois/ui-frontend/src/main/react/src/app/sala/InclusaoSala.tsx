import { useMutation, useQueryClient } from '@tanstack/react-query';
import { useNavigate } from 'react-router';
import { clienteConsultas as cliente, mensagemErro, useNotificacoes } from '../../d5';
import {
  CAMINHO_SALAS,
  caminhoSala,
  chaveSalas,
  consultaMateriasParaSala,
  criarSala,
  type DadosSala,
} from './api';
import { FormularioSala } from './FormularioSala';
import { Voltar } from './Voltar';

export const loader = () => cliente.ensureQueryData(consultaMateriasParaSala);

/** Criação de uma sala (RN001): quem cria entra como professor e o código é gerado pelo sistema. */
export function InclusaoSala() {
  const navegar = useNavigate();
  const clienteConsultas = useQueryClient();
  const { publicar } = useNotificacoes();

  const criar = useMutation({
    mutationFn: criarSala,
    onSuccess: async ({ identificador }, dados: DadosSala) => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveSalas });
      publicar('sucesso', `Sala "${dados.nome}" criada. Passe o código de convite aos alunos.`, 1);
      navegar(caminhoSala(identificador));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Nova sala</h1>
      <p className="text-secondary mb-4">
        A sala começa ativa, sem monitores nem alunos. O código de convite é gerado ao criar.
      </p>
      <FormularioSala
        inicial={{ nome: '', materia: '', descricao: '', professores: [], maximoMonitores: '2' }}
        criacao
        rotuloSalvar="Criar sala"
        salvando={criar.isPending}
        cancelarPara={CAMINHO_SALAS}
        aoSalvar={(dados) => criar.mutate(dados)}
      />
    </div>
  );
}

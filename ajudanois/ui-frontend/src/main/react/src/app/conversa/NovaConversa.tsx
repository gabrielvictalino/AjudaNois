import { useMutation, useSuspenseQuery } from '@tanstack/react-query';
import { Card } from 'react-bootstrap';
import { useNavigate } from 'react-router';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../d5';
import {
  caminhoConversa,
  chaveConversas,
  consultaParticipantes,
  iniciarConversa,
  type Pessoa,
} from './api';
import { GrupoPessoas } from './GrupoPessoas';
import { Voltar } from './Voltar';

export const loader = () => clienteConsultas.ensureQueryData(consultaParticipantes());

/**
 * RN001 e RN002: as pessoas de cada sala ativa, separadas em professores, monitores e alunos.
 * Clicar no avatar abre a conversa individual com a pessoa (a mesma, se já conversaram).
 */
export function NovaConversa() {
  const { data: salas } = useSuspenseQuery(consultaParticipantes());
  const navigate = useNavigate();
  const { publicar } = useNotificacoes();
  const iniciar = useMutation({
    mutationFn: (pessoa: Pessoa) => iniciarConversa(pessoa.email),
    onSuccess: async ({ identificador }) => {
      await clienteConsultas.invalidateQueries({ queryKey: chaveConversas });
      navigate(caminhoConversa(identificador));
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
  const abrindo = iniciar.isPending ? (iniciar.variables?.email ?? null) : null;

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Nova conversa</h1>
      <p className="text-secondary mb-4">
        Clique na pessoa para conversar em particular. Você conversa com quem participa de alguma
        sala ativa com você.
      </p>
      {salas.length === 0 && (
        <Card className="shadow-sm">
          <Card.Body className="text-secondary">
            Você ainda não participa de nenhuma sala ativa.
          </Card.Body>
        </Card>
      )}
      {salas.map((sala) => (
        <Card key={sala.sala} className="shadow-sm mb-4">
          <Card.Header className="bg-white fw-semibold">{sala.nome}</Card.Header>
          <Card.Body>
            <GrupoPessoas
              titulo="Professores"
              pessoas={sala.professores}
              abrindo={abrindo}
              aoEscolher={iniciar.mutate}
            />
            <GrupoPessoas
              titulo="Monitores"
              pessoas={sala.monitores}
              abrindo={abrindo}
              aoEscolher={iniciar.mutate}
            />
            <GrupoPessoas
              titulo="Alunos"
              pessoas={sala.alunos}
              abrindo={abrindo}
              aoEscolher={iniciar.mutate}
            />
            {sala.professores.length + sala.monitores.length + sala.alunos.length === 0 && (
              <p className="text-secondary mb-0">Só você participa desta sala por enquanto.</p>
            )}
          </Card.Body>
        </Card>
      ))}
    </div>
  );
}

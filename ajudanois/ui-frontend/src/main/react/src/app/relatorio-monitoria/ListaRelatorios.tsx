import { Alert } from 'react-bootstrap';
import { Link } from 'react-router';
import { useAutenticacao } from '../../d5';
import type { Sala } from '../sala/api';
import { PainelRelatorios, lePorSala } from './PainelRelatorios';
import { AGREGADO, caminhoInclusao, type AutorizacoesRelatorio } from './api';

interface Props {
  /** Sala da aba "Relatórios"; sem ela, é a página do menu. */
  sala?: Sala;
}

/** Título, botão de novo relatório e a lista, ou o aviso para quem não lê relatórios (RN002). */
export function ListaRelatorios({ sala }: Props) {
  const { autorizacoes: papeis, autorizacoesDe } = useAutenticacao();
  const autorizacoes = autorizacoesDe<AutorizacoesRelatorio>(AGREGADO);
  // RN001 e RN009: escreve o monitor, e só nas salas ativas em que é monitor.
  const escreve =
    !!autorizacoes?.incluir && (!sala || (sala.papel === 'MONITOR' && sala.situacao === 'ATIVA'));
  const Titulo = sala ? 'h2' : 'h1';

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <Titulo className={sala ? 'h4 mb-1' : 'h3 mb-1'}>Relatórios de monitoria</Titulo>
          <p className="text-secondary mb-0">
            O monitor conta como vai a monitoria: o que foi trabalhado, as dificuldades da turma e
            sugestões. O professor da sala e a coordenação leem os relatórios enviados.
          </p>
        </div>
        {escreve && (
          <Link to={caminhoInclusao(sala?.identificador)} className="btn btn-primary">
            Novo relatório
          </Link>
        )}
      </div>

      {autorizacoes?.buscar ? (
        <PainelRelatorios
          sala={sala?.identificador}
          filtrosDeLeitor={lePorSala(papeis)}
          comRascunhos={papeis.includes('ALUNO')}
        />
      ) : (
        <Alert variant="info">
          Os relatórios de monitoria são escritos pelos monitores da sala e lidos pelo professor e
          pela coordenação.
        </Alert>
      )}
    </div>
  );
}

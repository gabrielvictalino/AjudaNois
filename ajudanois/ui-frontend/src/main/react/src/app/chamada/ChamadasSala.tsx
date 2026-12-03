import { useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas } from '../../d5';
import { CabecalhoSala } from '../sala/CabecalhoSala';
import { consultaSala } from '../sala/api';
import { consultaChamadas, consultaMinhaPresenca } from './api';
import { ListaChamadas } from './ListaChamadas';
import { PresencaAlunoSala } from './PresencaAlunoSala';

export async function loader({ request }: LoaderFunctionArgs) {
  const sala = new URL(request.url).searchParams.get('sala') ?? '';
  const dados = await clienteConsultas.ensureQueryData(consultaSala(sala));
  return dados.papel === 'ALUNO'
    ? clienteConsultas.ensureQueryData(consultaMinhaPresenca(sala))
    : clienteConsultas.ensureQueryData(consultaChamadas(sala));
}

/**
 * Aba "Presença" da sala (F11). O monitor, o professor e a coordenação veem as chamadas da sala
 * (RN011); o aluno vê a própria presença nela (RN009).
 */
export function ChamadasSala() {
  const [parametros] = useSearchParams();
  const sala = parametros.get('sala') ?? '';
  return (
    <CabecalhoSala id={sala}>
      {(dados) =>
        dados.papel === 'ALUNO' ? (
          <PresencaAlunoSala sala={sala} />
        ) : (
          <ListaChamadas sala={sala} ativa={dados.situacao === 'ATIVA'} />
        )
      }
    </CabecalhoSala>
  );
}

import { useSearchParams, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, consultaAutenticacao } from '../../d5';
import { CabecalhoSala } from '../sala/CabecalhoSala';
import { consultaSala, consultaSalas } from '../sala/api';
import { ListaRelatorios } from './ListaRelatorios';
import { consultaDaPagina, lePorSala } from './PainelRelatorios';
import { AGREGADO, type AutorizacoesRelatorio } from './api';

export async function loader({ request }: LoaderFunctionArgs) {
  const parametros = new URL(request.url).searchParams;
  const sala = parametros.get('sala');
  const usuario = await clienteConsultas.ensureQueryData(consultaAutenticacao);
  const espera: Promise<unknown>[] = [];
  if (sala) {
    espera.push(clienteConsultas.ensureQueryData(consultaSala(sala)));
  }
  if ((usuario?.[AGREGADO] as AutorizacoesRelatorio | undefined)?.buscar) {
    espera.push(clienteConsultas.ensureQueryData(consultaDaPagina(parametros)));
    if (!sala && lePorSala(usuario?.autorizacoes ?? [])) {
      espera.push(clienteConsultas.ensureQueryData(consultaSalas()));
    }
  }
  await Promise.all(espera);
  return null;
}

/**
 * Página da F12 - Relatório de monitoria. Pelo menu, lista os relatórios que a pessoa pode ler; com
 * `?sala=`, é a aba "Relatórios" da sala, com o cabeçalho e as abas dela.
 */
export function RelatoriosMonitoria() {
  const [parametros] = useSearchParams();
  const sala = parametros.get('sala');
  if (sala) {
    return <CabecalhoSala id={sala}>{(dados) => <ListaRelatorios sala={dados} />}</CabecalhoSala>;
  }
  return <ListaRelatorios />;
}

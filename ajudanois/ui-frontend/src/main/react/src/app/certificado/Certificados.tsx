import { Alert } from 'react-bootstrap';
import { Link, type LoaderFunctionArgs } from 'react-router';
import { clienteConsultas, consultaAutenticacao, useAutenticacao } from '../../d5';
import { consultaDaPagina, PainelCertificados } from './PainelCertificados';
import { ResumoMonitor } from './ResumoMonitor';
import {
  AGREGADO,
  CAMINHO_GERACAO,
  CAMINHO_VERIFICACAO,
  consultaResumo,
  type AutorizacoesCertificado,
} from './api';

export async function loader({ request }: LoaderFunctionArgs) {
  const usuario = await clienteConsultas.ensureQueryData(consultaAutenticacao);
  const autorizacoes = usuario?.[AGREGADO] as AutorizacoesCertificado | undefined;
  if (autorizacoes?.buscar) {
    const espera: Promise<unknown>[] = [
      clienteConsultas.ensureQueryData(consultaDaPagina(new URL(request.url).searchParams)),
    ];
    // Quem não dá o aval é o monitor: ele vê também o resumo das horas.
    if (!autorizacoes.aprovar) {
      espera.push(clienteConsultas.ensureQueryData(consultaResumo));
    }
    await Promise.all(espera);
  }
  return null;
}

/**
 * Página da F08 - Certificados de monitoria. O monitor vê os próprios certificados e as horas já
 * usadas; o professor e a coordenação, os certificados de que dão o aval.
 */
export function Certificados() {
  const { autorizacoesDe } = useAutenticacao();
  const autorizacoes = autorizacoesDe<AutorizacoesCertificado>(AGREGADO);
  /** Professor e coordenação dão o aval; o monitor vê só os seus. */
  const avaliador = autorizacoes?.aprovar ?? false;

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Certificados de monitoria</h1>
          <p className="text-secondary mb-0">
            {avaliador
              ? 'Ao fim de cada semestre, cada monitoria ganha um certificado, que sai depois do aval do professor da matéria ou da coordenação.'
              : 'Ao fim de cada semestre, cada monitoria sua ganha um certificado. Depois do aval, você visualiza e baixa o PDF.'}
          </p>
        </div>
        <div className="d-flex flex-wrap gap-2">
          <Link to={CAMINHO_VERIFICACAO} className="btn btn-outline-secondary">
            Verificar um certificado
          </Link>
          {autorizacoes?.gerar && (
            <Link to={CAMINHO_GERACAO} className="btn btn-primary">
              Gerar certificados
            </Link>
          )}
        </div>
      </div>

      {autorizacoes?.buscar ? (
        <>
          {!avaliador && <ResumoMonitor />}
          <PainelCertificados avaliador={avaliador} />
        </>
      ) : (
        <Alert variant="info">
          Os certificados são dos monitores. Quando você for aprovado num processo seletivo e
          concluir a monitoria, o seu certificado aparece aqui.
        </Alert>
      )}
    </div>
  );
}

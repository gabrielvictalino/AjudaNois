import { Alert } from 'react-bootstrap';
import { Link } from 'react-router';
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

export async function loader() {
  const usuario = await clienteConsultas.ensureQueryData(consultaAutenticacao);
  const autorizacoes = usuario?.[AGREGADO] as AutorizacoesCertificado | undefined;
  if (autorizacoes?.buscar) {
    const espera: Promise<unknown>[] = [clienteConsultas.ensureQueryData(consultaDaPagina())];
    // Quem não vê o histórico é o monitor: ele vê também o resumo das horas.
    if (!autorizacoes.verHistorico) {
      espera.push(clienteConsultas.ensureQueryData(consultaResumo));
    }
    await Promise.all(espera);
  }
  return null;
}

/**
 * Página da F08 - Certificados de monitoria. O monitor vê os próprios certificados e as horas já
 * usadas; o professor, os das matérias que leciona; a coordenação vê todos e dá o aval.
 */
export function Certificados() {
  const { autorizacoesDe } = useAutenticacao();
  const autorizacoes = autorizacoesDe<AutorizacoesCertificado>(AGREGADO);
  /** Professor e coordenação acompanham os certificados (RN016); o monitor vê só os seus. */
  const acompanha = autorizacoes?.verHistorico ?? false;

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 className="h3 mb-1">Certificados de monitoria</h1>
          <p className="text-secondary mb-0">
            {acompanha
              ? 'Ao fim de cada semestre, cada monitoria ganha um certificado, que sai depois do aval da coordenação.'
              : 'Ao fim de cada semestre, cada monitoria sua ganha um certificado. Depois do aval da coordenação, você visualiza e baixa o PDF.'}
          </p>
        </div>
        <div className="d-flex flex-wrap gap-2">
          <Link to={CAMINHO_VERIFICACAO} className="btn btn-outline-secondary">
            Verificar um certificado
          </Link>
          {autorizacoes?.gerar && (
            <Link to={CAMINHO_GERACAO} className="btn btn-primary">
              Gerar certificados agora
            </Link>
          )}
        </div>
      </div>

      {autorizacoes?.buscar ? (
        <>
          {!acompanha && <ResumoMonitor />}
          <PainelCertificados comMonitor={acompanha} />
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

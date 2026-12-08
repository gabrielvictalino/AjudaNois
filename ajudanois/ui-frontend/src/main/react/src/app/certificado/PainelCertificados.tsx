import { useSuspenseQuery } from '@tanstack/react-query';
import { Card } from 'react-bootstrap';
import { TabelaCertificados } from './TabelaCertificados';
import { consultaCertificados } from './api';

/** Todos os certificados que a pessoa pode ver (RN013). */
export function consultaDaPagina() {
  return consultaCertificados({});
}

interface Props {
  /** Professor e coordenação veem a coluna do monitor. */
  comMonitor: boolean;
}

export function PainelCertificados({ comMonitor }: Props) {
  const { data: certificados } = useSuspenseQuery(consultaDaPagina());

  return (
    <Card className="shadow-sm">
      {certificados.length === 0 ? (
        <Card.Body>
          <p className="text-secondary mb-0">Nenhum certificado encontrado.</p>
        </Card.Body>
      ) : (
        <TabelaCertificados certificados={certificados} comMonitor={comMonitor} />
      )}
    </Card>
  );
}

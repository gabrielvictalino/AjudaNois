import { Alert } from 'react-bootstrap';
import type { PreviaAval } from './api';

interface Props {
  previa: PreviaAval;
  monitor: string;
}

/** RN007: antes de decidir, quem dá o aval vê as horas que o certificado vai receber. */
export function PreviaDoAval({ previa, monitor }: Props) {
  return (
    <Alert variant="info">
      {previa.horasPrevistas > 0
        ? `Vai receber ${previa.horasPrevistas} horas`
        : 'Vai sair sem horas complementares: limite de monitorias atingido'}{' '}
      · {monitor} já usou {previa.monitoriasComHorasUsadas} de {previa.limiteMonitorias} monitorias
      com horas.
    </Alert>
  );
}

import { useSuspenseQuery } from '@tanstack/react-query';
import { Alert } from 'react-bootstrap';
import { useParams } from 'react-router';
import { clienteConsultas } from '../../d5';
import { FormularioAssinatura } from './FormularioAssinatura';
import { Voltar } from './Voltar';
import { alterarAssinatura, consultaAssinatura, type DadosAssinatura } from './api';
import { useSalvarConfiguracao } from './useSalvarConfiguracao';

export const loader = () => clienteConsultas.ensureQueryData(consultaAssinatura);

/** RN002: alterar a assinatura não muda os certificados já emitidos. */
export function AlteracaoAssinatura() {
  const { id = '' } = useParams();
  const { data } = useSuspenseQuery(consultaAssinatura);
  const salvar = useSalvarConfiguracao(
    (assinatura: DadosAssinatura) => alterarAssinatura(id, assinatura),
    'Assinatura alterada.',
  );
  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">Alterar assinatura</h1>
      {data.agregado ? (
        <>
          <Alert variant="info">
            Os certificados já emitidos guardam a assinatura usada e não mudam.
          </Alert>
          <FormularioAssinatura
            inicial={data.agregado}
            salvando={salvar.isPending}
            aoSalvar={(assinatura) => salvar.mutate(assinatura)}
          />
        </>
      ) : (
        <Alert variant="warning">Nenhuma assinatura cadastrada.</Alert>
      )}
    </div>
  );
}

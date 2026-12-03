import { FormularioAssinatura } from './FormularioAssinatura';
import { Voltar } from './Voltar';
import { incluirAssinatura } from './api';
import { useSalvarConfiguracao } from './useSalvarConfiguracao';

/** RN001: a coordenação cadastra a assinatura única dos certificados. */
export function InclusaoAssinatura() {
  const salvar = useSalvarConfiguracao(incluirAssinatura, 'Assinatura cadastrada.');
  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-4">Cadastrar assinatura</h1>
      <FormularioAssinatura
        inicial={{ nome: '', cargo: '', imagem: null }}
        salvando={salvar.isPending}
        aoSalvar={(assinatura) => salvar.mutate(assinatura)}
      />
    </div>
  );
}

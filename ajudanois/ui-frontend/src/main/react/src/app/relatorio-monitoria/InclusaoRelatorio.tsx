import { useSuspenseQuery } from '@tanstack/react-query';
import { Alert } from 'react-bootstrap';
import { useSearchParams } from 'react-router';
import { clienteConsultas, useAutenticacao } from '../../d5';
import { FormularioRelatorio, type RelatorioPreenchido } from './FormularioRelatorio';
import { Voltar } from './Voltar';
import { caminhoPesquisa, consultaInclusao, incluirRelatorio } from './api';
import { useSalvarRelatorio } from './useSalvarRelatorio';

export const loader = () => clienteConsultas.ensureQueryData(consultaInclusao);

/** Novo relatório, salvo como rascunho (RN001 e RN006). */
export function InclusaoRelatorio() {
  const [parametros] = useSearchParams();
  const salaDaAba = parametros.get('sala');
  const { usuario } = useAutenticacao();
  const { data } = useSuspenseQuery(consultaInclusao);
  const salvar = useSalvarRelatorio(
    (campos: RelatorioPreenchido) =>
      incluirRelatorio({
        sala: campos.sala,
        monitor: usuario ?? '',
        titulo: campos.titulo.trim(),
        periodo: { inicio: campos.inicio, fim: campos.fim },
        texto: campos.texto.trim(),
        anexos: campos.anexos,
      }),
    'Rascunho salvo. Abra o relatório para enviá-lo ao professor e à coordenação.',
    caminhoPesquisa(salaDaAba),
  );
  const escolhida = data.salas.some((sala) => sala.identificador === salaDaAba) ? salaDaAba : '';

  return (
    <div>
      <Voltar />
      <h1 className="h3 mb-1">Novo relatório de monitoria</h1>
      <p className="text-secondary mb-4">
        O relatório fica como rascunho, visto só por você, até ser enviado.
      </p>
      {data.salas.length === 0 ? (
        <Alert variant="info">
          Você não é monitor de nenhuma sala ativa, por isso não pode escrever relatórios.
        </Alert>
      ) : (
        <FormularioRelatorio
          inicial={{ sala: escolhida ?? '', titulo: '', inicio: '', fim: '', texto: '' }}
          salas={data.salas}
          salvando={salvar.isPending}
          cancelar={caminhoPesquisa(salaDaAba)}
          aoSalvar={salvar.mutate}
        />
      )}
    </div>
  );
}

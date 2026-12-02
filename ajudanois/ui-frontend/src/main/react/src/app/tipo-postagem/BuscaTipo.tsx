import { useQuery } from '@tanstack/react-query';
import { Alert, Button, Form, InputGroup } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { useSearchParams } from 'react-router';
import { mensagemErro } from '../../d5';
import { consultaTipos } from './api';
import { TabelaTipos } from './TabelaTipos';
import { Voltar } from './Voltar';

/** Busca de tipos por parte do nome; o texto buscado fica na URL. */
export function BuscaTipo() {
  const [parametros, setParametros] = useSearchParams();
  const nome = parametros.get('nome') ?? '';
  const { register, handleSubmit } = useForm({ defaultValues: { nome } });
  const consulta = useQuery({ ...consultaTipos({ nome }), enabled: nome !== '' });

  return (
    <div>
      <h1 className="h3 mb-1">Buscar tipo pelo nome</h1>
      <p className="text-secondary mb-4">Digite o nome inteiro ou só uma parte dele.</p>
      <Form
        onSubmit={handleSubmit((dados) => setParametros({ nome: dados.nome.trim() }))}
        style={{ maxWidth: '28rem' }}
        className="mb-4"
      >
        <InputGroup>
          <Form.Control aria-label="Nome" placeholder="Ex.: aula" {...register('nome')} />
          <Button type="submit">Buscar</Button>
        </InputGroup>
      </Form>
      {consulta.isError && <Alert variant="danger">{mensagemErro(consulta.error)}</Alert>}
      {consulta.data && (
        <TabelaTipos tipos={consulta.data} acoes={['editar', 'desativar', 'reativar', 'excluir']} />
      )}
      <Voltar />
    </div>
  );
}

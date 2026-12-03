import { useQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Container, Form, Spinner } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link, useSearchParams } from 'react-router';
import { mensagemErro, useAutenticacao } from '../../d5';
import {
  CAMINHO_PESQUISA,
  consultaVerificacao,
  formatarData,
  textoHoras,
  type Verificacao,
} from './api';

function Resultado({ verificacao }: { verificacao: Verificacao }) {
  if (verificacao.resultado === 'INEXISTENTE') {
    return <Alert variant="warning">Nenhum certificado com este código.</Alert>;
  }
  if (verificacao.resultado === 'CANCELADO') {
    return (
      <Alert variant="danger">
        Certificado cancelado: o código {verificacao.codigo} não vale mais.
      </Alert>
    );
  }
  return (
    <Alert variant="success">
      <Alert.Heading className="h5">Certificado válido</Alert.Heading>
      <p className="mb-0">
        {verificacao.monitor} foi monitor de {verificacao.materia} no semestre{' '}
        {verificacao.semestre}.
        <br />
        {textoHoras(verificacao.horas)} · emitido em {formatarData(verificacao.emitidoEm)} · código{' '}
        {verificacao.codigo}
      </p>
    </Alert>
  );
}

/** RN015: qualquer pessoa, sem login, confere o certificado pelo código público. */
export function VerificacaoCertificado() {
  const { autenticado } = useAutenticacao();
  const [parametros, setParametros] = useSearchParams();
  const codigo = (parametros.get('codigo') ?? '').trim().toUpperCase();
  const { register, handleSubmit } = useForm({ values: { codigo } });
  const consulta = useQuery({ ...consultaVerificacao(codigo), enabled: codigo !== '' });

  return (
    <Container className="py-5" style={{ maxWidth: '40rem' }}>
      {autenticado ? (
        <Link to={CAMINHO_PESQUISA} className="btn btn-link px-0 mb-3">
          ← Certificados
        </Link>
      ) : (
        <Link to="/login" className="btn btn-link px-0 mb-3">
          Entrar no AjudaNois
        </Link>
      )}
      <h1 className="h3 mb-1">Verificar certificado de monitoria</h1>
      <p className="text-secondary">
        Digite o código impresso no certificado, por exemplo AN-2027-001.
      </p>
      <Card className="shadow-sm mb-4">
        <Card.Body>
          <Form
            className="d-flex gap-2"
            onSubmit={handleSubmit(({ codigo: novo }) =>
              setParametros({ codigo: novo.trim().toUpperCase() }),
            )}
          >
            <Form.Control
              aria-label="Código do certificado"
              placeholder="AN-2027-001"
              {...register('codigo')}
            />
            <Button type="submit">Verificar</Button>
          </Form>
        </Card.Body>
      </Card>
      {consulta.isFetching && <Spinner animation="border" size="sm" role="status" />}
      {consulta.isError && <Alert variant="danger">{mensagemErro(consulta.error)}</Alert>}
      {consulta.data && !consulta.isFetching && <Resultado verificacao={consulta.data} />}
    </Container>
  );
}

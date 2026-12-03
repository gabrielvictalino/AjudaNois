import { Button, Card, Form } from 'react-bootstrap';
import { useForm } from 'react-hook-form';
import { Link } from 'react-router';
import type { Pessoa } from '../sala/api';
import type { TipoPostagemResumo, TipoSistema } from '../tipo-postagem/api';
import {
  formatarTamanho,
  lerArquivo,
  TAMANHO_MAXIMO_ANEXO,
  type Anexo,
  type Postagem,
} from './api';

export interface DadosPostagem {
  tipo: string;
  titulo: string;
  texto: string;
  link: string;
  aulaData: string;
  aulaHorario: string;
  aulaLink: string;
  unidade: string;
  /** `sala` envia para a sala toda; `escolhidos`, só para os alunos marcados (RN005). */
  alcance: 'sala' | 'escolhidos';
  destinatarios: string[];
  urgente: boolean;
  fixado: boolean;
  arquivo: FileList | null;
  removerAnexo: boolean;
}

/** Campos da postagem que dependem do tipo; os demais (sala, autor, datas) vêm de quem chama. */
export type CamposPostagem = Pick<
  Postagem,
  'tipo' | 'modelo' | 'titulo' | 'texto' | 'link' | 'anexo' | 'aula' | 'comunicado' | 'unidade'
>;

interface Props {
  inicial: DadosPostagem;
  /** Tipos que podem ser escolhidos; na alteração o tipo é fixo (RN011). */
  tipos: TipoPostagemResumo[];
  tipoFixo: boolean;
  alunos: Pessoa[];
  /** Anexo já guardado, na alteração. */
  anexoAtual: Anexo | null;
  /** Na alteração, a fixação usa a ação própria (RN010, RN011). */
  mostrarFixar: boolean;
  rotuloSalvar: string;
  salvando: boolean;
  cancelar: string;
  aoSalvar: (campos: CamposPostagem) => void;
  aoErro: (mensagem: string) => void;
}

export const modeloDo = (tipo: TipoPostagemResumo | undefined): TipoSistema =>
  tipo?.sistema ?? 'EXTRA';

const vazio = (valor: string) => (valor.trim() ? valor.trim() : null);

/** Formulário da postagem, com os campos que o tipo escolhido exige (F06, campos por tipo). */
export function FormularioPostagem({
  inicial,
  tipos,
  tipoFixo,
  alunos,
  anexoAtual,
  mostrarFixar,
  rotuloSalvar,
  salvando,
  cancelar,
  aoSalvar,
  aoErro,
}: Props) {
  const {
    register,
    handleSubmit,
    watch,
    formState: { errors },
  } = useForm<DadosPostagem>({ defaultValues: inicial });
  const tipo = tipos.find((opcao) => opcao.identificador === watch('tipo'));
  const modelo = modeloDo(tipo);
  const alcance = watch('alcance');
  const removerAnexo = watch('removerAnexo');
  const aceitaAnexo = modelo === 'MATERIAL_DIDATICO' || modelo === 'EXTRA';
  const aceitaLink = aceitaAnexo;
  const obrigatorio = (rotulo: string) => ({ required: `Preencha ${rotulo}.` });

  const enviar = async (dados: DadosPostagem) => {
    let anexo: Anexo | null = null;
    if (aceitaAnexo) {
      const arquivo = dados.arquivo?.[0];
      if (arquivo) {
        if (arquivo.size > TAMANHO_MAXIMO_ANEXO) {
          aoErro('O arquivo tem no máximo 10 MB.');
          return;
        }
        anexo = await lerArquivo(arquivo);
      } else if (anexoAtual && !dados.removerAnexo) {
        anexo = anexoAtual;
      }
    }
    aoSalvar({
      tipo: dados.tipo,
      modelo,
      titulo: dados.titulo.trim(),
      texto: vazio(dados.texto),
      link: aceitaLink ? vazio(dados.link) : null,
      anexo,
      aula:
        modelo === 'AULA'
          ? {
              data: dados.aulaData,
              horarioInicio: dados.aulaHorario,
              linkExterno: dados.aulaLink.trim(),
            }
          : null,
      comunicado:
        modelo === 'COMUNICADO'
          ? {
              destinatarios: dados.alcance === 'sala' ? [] : dados.destinatarios,
              urgente: dados.urgente,
              fixado: dados.fixado,
              leituras: [],
            }
          : null,
      unidade: modelo === 'MATERIAL_DIDATICO' ? vazio(dados.unidade) : null,
    });
  };

  const rotuloTexto =
    modelo === 'COMUNICADO'
      ? 'Mensagem'
      : modelo === 'AULA'
        ? 'Conteúdo (opcional)'
        : modelo === 'MATERIAL_DIDATICO'
          ? 'Descrição (opcional)'
          : 'Texto';

  return (
    <Card className="shadow-sm" style={{ maxWidth: '44rem' }}>
      <Card.Body>
        <Form noValidate onSubmit={handleSubmit(enviar)}>
          <Form.Group className="mb-3" controlId="postagem-tipo">
            <Form.Label>Tipo</Form.Label>
            <Form.Select disabled={tipoFixo} {...register('tipo')}>
              {tipos.map((opcao) => (
                <option key={opcao.identificador} value={opcao.identificador}>
                  {opcao.nome}
                </option>
              ))}
            </Form.Select>
            {tipoFixo && <Form.Text>O tipo não muda depois da publicação.</Form.Text>}
          </Form.Group>

          <Form.Group className="mb-3" controlId="postagem-titulo">
            <Form.Label>Título</Form.Label>
            <Form.Control
              maxLength={120}
              isInvalid={Boolean(errors.titulo)}
              {...register('titulo', obrigatorio('o título'))}
            />
            <Form.Control.Feedback type="invalid">{errors.titulo?.message}</Form.Control.Feedback>
          </Form.Group>

          {modelo === 'AULA' && (
            <>
              <div className="row g-3 mb-3">
                <Form.Group className="col-sm-6" controlId="postagem-aula-data">
                  <Form.Label>Data</Form.Label>
                  <Form.Control
                    type="date"
                    isInvalid={Boolean(errors.aulaData)}
                    {...register('aulaData', obrigatorio('a data'))}
                  />
                  <Form.Control.Feedback type="invalid">
                    {errors.aulaData?.message}
                  </Form.Control.Feedback>
                </Form.Group>
                <Form.Group className="col-sm-6" controlId="postagem-aula-horario">
                  <Form.Label>Horário de início</Form.Label>
                  <Form.Control
                    type="time"
                    isInvalid={Boolean(errors.aulaHorario)}
                    {...register('aulaHorario', obrigatorio('o horário de início'))}
                  />
                  <Form.Control.Feedback type="invalid">
                    {errors.aulaHorario?.message}
                  </Form.Control.Feedback>
                </Form.Group>
              </div>
              <Form.Group className="mb-3" controlId="postagem-aula-link">
                <Form.Label>Link da aula</Form.Label>
                <Form.Control
                  type="url"
                  maxLength={500}
                  placeholder="https://meet.google.com/..."
                  isInvalid={Boolean(errors.aulaLink)}
                  {...register('aulaLink', obrigatorio('o link da aula'))}
                />
                <Form.Text>Google Meet ou outro serviço. A aula acontece fora do sistema.</Form.Text>
                <Form.Control.Feedback type="invalid">
                  {errors.aulaLink?.message}
                </Form.Control.Feedback>
              </Form.Group>
            </>
          )}

          {modelo === 'MATERIAL_DIDATICO' && (
            <Form.Group className="mb-3" controlId="postagem-unidade">
              <Form.Label>Unidade ou assunto</Form.Label>
              <Form.Control
                maxLength={120}
                isInvalid={Boolean(errors.unidade)}
                {...register('unidade', obrigatorio('a unidade ou o assunto'))}
              />
              <Form.Control.Feedback type="invalid">{errors.unidade?.message}</Form.Control.Feedback>
            </Form.Group>
          )}

          <Form.Group className="mb-3" controlId="postagem-texto">
            <Form.Label>{rotuloTexto}</Form.Label>
            <Form.Control
              as="textarea"
              rows={5}
              maxLength={5000}
              isInvalid={Boolean(errors.texto)}
              {...register(
                'texto',
                modelo === 'COMUNICADO' || modelo === 'EXTRA'
                  ? obrigatorio(modelo === 'COMUNICADO' ? 'a mensagem' : 'o texto')
                  : {},
              )}
            />
            <Form.Text>No máximo 5.000 caracteres.</Form.Text>
            <Form.Control.Feedback type="invalid">{errors.texto?.message}</Form.Control.Feedback>
          </Form.Group>

          {modelo === 'COMUNICADO' && (
            <fieldset className="mb-3">
              <legend className="form-label fs-6">Destinatários</legend>
              <Form.Check
                type="radio"
                id="postagem-alcance-sala"
                value="sala"
                label="A sala toda"
                {...register('alcance')}
              />
              <Form.Check
                type="radio"
                id="postagem-alcance-escolhidos"
                value="escolhidos"
                label="Alunos específicos"
                {...register('alcance')}
              />
              {alcance === 'escolhidos' && (
                <div className="border rounded p-2 mt-2">
                  {alunos.length === 0 ? (
                    <p className="text-secondary mb-0">A sala ainda não tem alunos.</p>
                  ) : (
                    alunos.map((aluno) => (
                      <Form.Check
                        key={aluno.email}
                        id={`postagem-destinatario-${aluno.email}`}
                        value={aluno.email}
                        label={`${aluno.nome} (${aluno.email})`}
                        {...register('destinatarios', {
                          validate: (valor, dados) =>
                            dados.alcance === 'sala' ||
                            valor.length > 0 ||
                            'Escolha pelo menos um aluno.',
                        })}
                      />
                    ))
                  )}
                  {errors.destinatarios && (
                    <div className="text-danger small">{errors.destinatarios.message}</div>
                  )}
                </div>
              )}
              <Form.Check
                className="mt-3"
                id="postagem-urgente"
                label="Urgente"
                {...register('urgente')}
              />
              {mostrarFixar && (
                <Form.Check id="postagem-fixado" label="Fixar no topo do mural" {...register('fixado')} />
              )}
            </fieldset>
          )}

          {aceitaLink && (
            <Form.Group className="mb-3" controlId="postagem-link">
              <Form.Label>Link {modelo === 'EXTRA' && '(opcional)'}</Form.Label>
              <Form.Control type="url" maxLength={500} placeholder="https://..." {...register('link')} />
            </Form.Group>
          )}

          {aceitaAnexo && (
            <Form.Group className="mb-3" controlId="postagem-arquivo">
              <Form.Label>
                {anexoAtual && !removerAnexo ? 'Trocar o arquivo' : 'Arquivo'}{' '}
                {modelo === 'EXTRA' && '(opcional)'}
              </Form.Label>
              <Form.Control type="file" {...register('arquivo')} />
              <Form.Text>
                Qualquer formato, até 10 MB.
                {modelo === 'MATERIAL_DIDATICO' && ' Informe um arquivo, um link ou os dois.'}
              </Form.Text>
              {anexoAtual && (
                <Form.Check
                  className="mt-2"
                  id="postagem-remover-anexo"
                  label={`Remover o arquivo atual (${anexoAtual.nome}, ${formatarTamanho(
                    Math.floor((anexoAtual.conteudo.length * 3) / 4),
                  )})`}
                  {...register('removerAnexo')}
                />
              )}
            </Form.Group>
          )}

          <div className="d-flex gap-2">
            <Button type="submit" disabled={salvando}>
              {rotuloSalvar}
            </Button>
            <Link to={cancelar} className="btn btn-outline-secondary">
              Cancelar
            </Link>
          </div>
        </Form>
      </Card.Body>
    </Card>
  );
}

import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';
import Mensagem from '../components/Mensagem.jsx';

const ABAS = ['Semestres', 'Cursos', 'Disciplinas', 'Professores', 'Alunos'];

export default function Secretaria() {
  const [aba, setAba] = useState('Semestres');

  return (
    <>
      <nav className="abas">
        {ABAS.map((nome) => (
          <button key={nome} className={`aba ${aba === nome ? 'aba-ativa' : ''}`} onClick={() => setAba(nome)}>
            {nome}
          </button>
        ))}
      </nav>
      {aba === 'Semestres' && <Semestres />}
      {aba === 'Cursos' && <Cursos />}
      {aba === 'Disciplinas' && <Disciplinas />}
      {aba === 'Professores' && <Professores />}
      {aba === 'Alunos' && <Alunos />}
    </>
  );
}

/** Estado comum das telas de cadastro: lista, mensagem e acoes protegidas. */
function useCadastro(caminho) {
  const [itens, setItens] = useState([]);
  const [mensagem, setMensagem] = useState(null);

  const recarregar = useCallback(async () => {
    try {
      setItens(await api.get(caminho));
    } catch (e) {
      setMensagem({ tipo: 'erro', texto: e.message });
    }
  }, [caminho]);

  useEffect(() => {
    recarregar();
  }, [recarregar]);

  const executar = useCallback(
    async (acao, textoOk) => {
      setMensagem(null);
      try {
        const resultado = await acao();
        if (textoOk) setMensagem({ tipo: 'ok', texto: textoOk });
        await recarregar();
        return resultado ?? true;
      } catch (e) {
        setMensagem({ tipo: 'erro', texto: e.message });
        return false;
      }
    },
    [recarregar],
  );

  return { itens, mensagem, setMensagem, executar };
}

// ---------------------------------------------------------------- semestres

const SEMESTRE_VAZIO = { rotulo: '', inicioMatricula: '', fimMatricula: '' };

function Semestres() {
  const { itens, mensagem, executar } = useCadastro('/secretaria/semestres');
  const [form, setForm] = useState(SEMESTRE_VAZIO);
  const [editando, setEditando] = useState(null);

  async function salvar(e) {
    e.preventDefault();
    const ok = editando
      ? await executar(() => api.put(`/secretaria/semestres/${editando}`, form), 'Semestre atualizado.')
      : await executar(() => api.post('/secretaria/semestres', form), 'Semestre criado.');
    if (ok) {
      setForm(SEMESTRE_VAZIO);
      setEditando(null);
    }
  }

  function editar(s) {
    setEditando(s.id);
    setForm({ rotulo: s.rotulo, inicioMatricula: s.inicioMatricula, fimMatricula: s.fimMatricula });
  }

  async function encerrar(s) {
    if (!window.confirm(`Encerrar as matrículas de ${s.rotulo}? Disciplinas com menos de 3 alunos serão canceladas.`))
      return;
    const resultado = await executar(() => api.post(`/secretaria/semestres/${s.id}/encerrar`));
    if (resultado && resultado !== true) {
      const cancelados = resultado.codigosCancelados.length ? ` Canceladas: ${resultado.codigosCancelados.join(', ')}.` : '';
      window.alert(`Matrículas encerradas. Disciplinas ativas: ${resultado.disciplinasAtivas}.${cancelados}`);
    }
  }

  return (
    <>
      <Mensagem mensagem={mensagem} />
      <section className="cartao">
        <h2>{editando ? 'Editar semestre' : 'Novo semestre'}</h2>
        <form className="form-linha" onSubmit={salvar}>
          <label>
            Rótulo
            <input value={form.rotulo} placeholder="2026/2" onChange={(e) => setForm({ ...form, rotulo: e.target.value })} required />
          </label>
          <label>
            Início das matrículas
            <input type="date" value={form.inicioMatricula} onChange={(e) => setForm({ ...form, inicioMatricula: e.target.value })} required />
          </label>
          <label>
            Fim das matrículas
            <input type="date" value={form.fimMatricula} onChange={(e) => setForm({ ...form, fimMatricula: e.target.value })} required />
          </label>
          <button className="btn">{editando ? 'Salvar' : 'Criar'}</button>
          {editando && (
            <button type="button" className="btn btn-sec" onClick={() => { setEditando(null); setForm(SEMESTRE_VAZIO); }}>
              Cancelar
            </button>
          )}
        </form>
      </section>

      <section className="cartao">
        <h2>Semestres</h2>
        <table>
          <thead>
            <tr>
              <th>Semestre</th>
              <th>Período de matrículas</th>
              <th>Situação</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {itens.map((s) => (
              <tr key={s.id}>
                <td>{s.rotulo}</td>
                <td>
                  {new Date(s.inicioMatricula + 'T00:00').toLocaleDateString('pt-BR')} a{' '}
                  {new Date(s.fimMatricula + 'T00:00').toLocaleDateString('pt-BR')}
                </td>
                <td>
                  {s.matriculasEncerradas ? (
                    <span className="selo selo-neutro">Encerrado</span>
                  ) : s.periodoAberto ? (
                    <span className="selo selo-ok">Matrículas abertas</span>
                  ) : (
                    <span className="selo selo-neutro">Fora do período</span>
                  )}
                </td>
                <td className="acoes">
                  {!s.matriculasEncerradas && (
                    <>
                      <button className="btn btn-sec" onClick={() => editar(s)}>Editar</button>
                      <button className="btn" onClick={() => encerrar(s)}>Encerrar matrículas</button>
                    </>
                  )}
                  <button
                    className="btn btn-perigo"
                    onClick={() => window.confirm('Excluir semestre?') && executar(() => api.del(`/secretaria/semestres/${s.id}`), 'Semestre excluído.')}
                  >
                    Excluir
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {itens.length === 0 && <p className="vazio">Nenhum semestre cadastrado.</p>}
      </section>
    </>
  );
}

// -------------------------------------------------------------------- cursos

const CURSO_VAZIO = { nome: '', creditos: 240 };

function Cursos() {
  const { itens, mensagem, executar } = useCadastro('/secretaria/cursos');
  const [form, setForm] = useState(CURSO_VAZIO);
  const [editando, setEditando] = useState(null);

  async function salvar(e) {
    e.preventDefault();
    const corpo = { ...form, creditos: Number(form.creditos) };
    const ok = editando
      ? await executar(() => api.put(`/secretaria/cursos/${editando}`, corpo), 'Curso atualizado.')
      : await executar(() => api.post('/secretaria/cursos', corpo), 'Curso criado.');
    if (ok) {
      setForm(CURSO_VAZIO);
      setEditando(null);
    }
  }

  return (
    <>
      <Mensagem mensagem={mensagem} />
      <section className="cartao">
        <h2>{editando ? 'Editar curso' : 'Novo curso'}</h2>
        <form className="form-linha" onSubmit={salvar}>
          <label>
            Nome
            <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
          </label>
          <label>
            Créditos
            <input type="number" min="1" value={form.creditos} onChange={(e) => setForm({ ...form, creditos: e.target.value })} required />
          </label>
          <button className="btn">{editando ? 'Salvar' : 'Criar'}</button>
          {editando && (
            <button type="button" className="btn btn-sec" onClick={() => { setEditando(null); setForm(CURSO_VAZIO); }}>
              Cancelar
            </button>
          )}
        </form>
      </section>

      <section className="cartao">
        <h2>Cursos</h2>
        <table>
          <thead>
            <tr><th>Nome</th><th>Créditos</th><th /></tr>
          </thead>
          <tbody>
            {itens.map((c) => (
              <tr key={c.id}>
                <td>{c.nome}</td>
                <td>{c.creditos}</td>
                <td className="acoes">
                  <button className="btn btn-sec" onClick={() => { setEditando(c.id); setForm({ nome: c.nome, creditos: c.creditos }); }}>Editar</button>
                  <button className="btn btn-perigo" onClick={() => window.confirm('Excluir curso?') && executar(() => api.del(`/secretaria/cursos/${c.id}`), 'Curso excluído.')}>Excluir</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {itens.length === 0 && <p className="vazio">Nenhum curso cadastrado.</p>}
      </section>
    </>
  );
}

// -------------------------------------------------------------- disciplinas

const DISCIPLINA_VAZIA = { codigo: '', nome: '', creditos: 4, cursoId: '', professorId: '' };

function Disciplinas() {
  const [semestres, setSemestres] = useState([]);
  const [cursos, setCursos] = useState([]);
  const [professores, setProfessores] = useState([]);
  const [semestreId, setSemestreId] = useState('');
  const [itens, setItens] = useState([]);
  const [mensagem, setMensagem] = useState(null);
  const [form, setForm] = useState(DISCIPLINA_VAZIA);
  const [editando, setEditando] = useState(null);
  const [alunos, setAlunos] = useState(null);

  useEffect(() => {
    Promise.all([api.get('/secretaria/semestres'), api.get('/secretaria/cursos'), api.get('/secretaria/professores')])
      .then(([s, c, p]) => {
        setSemestres(s);
        setCursos(c);
        setProfessores(p);
        if (s[0]) setSemestreId(s[0].id);
      })
      .catch((e) => setMensagem({ tipo: 'erro', texto: e.message }));
  }, []);

  const recarregar = useCallback(async () => {
    if (!semestreId) return setItens([]);
    try {
      setItens(await api.get(`/secretaria/disciplinas?semestreId=${encodeURIComponent(semestreId)}`));
    } catch (e) {
      setMensagem({ tipo: 'erro', texto: e.message });
    }
  }, [semestreId]);

  useEffect(() => {
    recarregar();
    setAlunos(null);
  }, [recarregar]);

  async function executar(acao, textoOk) {
    setMensagem(null);
    try {
      await acao();
      if (textoOk) setMensagem({ tipo: 'ok', texto: textoOk });
      await recarregar();
      return true;
    } catch (e) {
      setMensagem({ tipo: 'erro', texto: e.message });
      return false;
    }
  }

  async function salvar(e) {
    e.preventDefault();
    const corpo = { ...form, creditos: Number(form.creditos), semestreId };
    const ok = editando
      ? await executar(() => api.put(`/secretaria/disciplinas/${editando}`, corpo), 'Disciplina atualizada.')
      : await executar(() => api.post('/secretaria/disciplinas', corpo), 'Disciplina criada.');
    if (ok) {
      setForm(DISCIPLINA_VAZIA);
      setEditando(null);
    }
  }

  async function verAlunos(d) {
    try {
      setAlunos({ disciplina: d, lista: await api.get(`/secretaria/disciplinas/${d.id}/alunos`) });
    } catch (e) {
      setMensagem({ tipo: 'erro', texto: e.message });
    }
  }

  const nomeCurso = (id) => cursos.find((c) => c.id === id)?.nome || '—';
  const semestreAtual = semestres.find((s) => s.id === semestreId);

  return (
    <>
      <div className="barra">
        <label className="seletor">
          Semestre
          <select value={semestreId} onChange={(e) => setSemestreId(e.target.value)}>
            {semestres.map((s) => <option key={s.id} value={s.id}>{s.rotulo}</option>)}
          </select>
        </label>
      </div>
      <Mensagem mensagem={mensagem} />

      {semestreAtual && (
        <section className="cartao">
          <h2>{editando ? 'Editar disciplina' : `Nova disciplina em ${semestreAtual.rotulo}`}</h2>
          <form className="form-linha" onSubmit={salvar}>
            <label>
              Código
              <input value={form.codigo} onChange={(e) => setForm({ ...form, codigo: e.target.value })} required />
            </label>
            <label>
              Nome
              <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
            </label>
            <label>
              Créditos
              <input type="number" min="1" value={form.creditos} onChange={(e) => setForm({ ...form, creditos: e.target.value })} required />
            </label>
            <label>
              Curso
              <select value={form.cursoId} onChange={(e) => setForm({ ...form, cursoId: e.target.value })} required>
                <option value="">Selecione</option>
                {cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
              </select>
            </label>
            <label>
              Professor
              <select value={form.professorId} onChange={(e) => setForm({ ...form, professorId: e.target.value })}>
                <option value="">Sem professor</option>
                {professores.map((p) => <option key={p.id} value={p.id}>{p.nome}</option>)}
              </select>
            </label>
            <button className="btn">{editando ? 'Salvar' : 'Criar'}</button>
            {editando && (
              <button type="button" className="btn btn-sec" onClick={() => { setEditando(null); setForm(DISCIPLINA_VAZIA); }}>
                Cancelar
              </button>
            )}
          </form>
        </section>
      )}

      <section className="cartao">
        <h2>Disciplinas do semestre</h2>
        <table>
          <thead>
            <tr><th>Código</th><th>Nome</th><th>Curso</th><th>Professor</th><th>Inscritos</th><th>Situação</th><th /></tr>
          </thead>
          <tbody>
            {itens.map((d) => (
              <tr key={d.id}>
                <td>{d.codigo}</td>
                <td>{d.nome}</td>
                <td>{nomeCurso(d.cursoId)}</td>
                <td>{d.professorNome || '—'}</td>
                <td>{d.inscritos}/{d.vagasMaximas}</td>
                <td>{{ ABERTA: 'Aberta', ATIVA: 'Ativa', CANCELADA: 'Cancelada' }[d.status]}</td>
                <td className="acoes">
                  <button className="btn btn-sec" onClick={() => verAlunos(d)}>Alunos</button>
                  <button
                    className="btn btn-sec"
                    onClick={() => {
                      setEditando(d.id);
                      setForm({ codigo: d.codigo, nome: d.nome, creditos: d.creditos, cursoId: d.cursoId, professorId: d.professorId || '' });
                    }}
                  >
                    Editar
                  </button>
                  <button className="btn btn-perigo" onClick={() => window.confirm('Excluir disciplina?') && executar(() => api.del(`/secretaria/disciplinas/${d.id}`), 'Disciplina excluída.')}>Excluir</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {itens.length === 0 && <p className="vazio">Nenhuma disciplina neste semestre.</p>}
      </section>

      {alunos && (
        <section className="cartao">
          <h2>Alunos em {alunos.disciplina.codigo}</h2>
          {alunos.lista.length === 0 ? (
            <p className="vazio">Nenhum aluno matriculado.</p>
          ) : (
            <table>
              <thead><tr><th>Matrícula</th><th>Nome</th><th>Tipo</th></tr></thead>
              <tbody>
                {alunos.lista.map((a) => (
                  <tr key={a.alunoId}>
                    <td>{a.numeroMatricula}</td>
                    <td>{a.nome}</td>
                    <td>{a.tipo === 'OBRIGATORIA' ? 'Obrigatória' : 'Optativa'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </section>
      )}
    </>
  );
}

// ------------------------------------------------------ professores e alunos

const PROFESSOR_VAZIO = { nome: '', login: '', senha: '', departamento: '' };

function Professores() {
  const { itens, mensagem, executar } = useCadastro('/secretaria/professores');
  const [form, setForm] = useState(PROFESSOR_VAZIO);
  const [editando, setEditando] = useState(null);

  async function salvar(e) {
    e.preventDefault();
    const ok = editando
      ? await executar(() => api.put(`/secretaria/professores/${editando}`, form), 'Professor atualizado.')
      : await executar(() => api.post('/secretaria/professores', form), 'Professor cadastrado.');
    if (ok) {
      setForm(PROFESSOR_VAZIO);
      setEditando(null);
    }
  }

  return (
    <>
      <Mensagem mensagem={mensagem} />
      <section className="cartao">
        <h2>{editando ? 'Editar professor' : 'Novo professor'}</h2>
        <form className="form-linha" onSubmit={salvar}>
          <label>Nome<input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required /></label>
          <label>Login<input value={form.login} onChange={(e) => setForm({ ...form, login: e.target.value })} required /></label>
          <label>
            Senha {editando && <small>(vazio mantém)</small>}
            <input type="password" value={form.senha} onChange={(e) => setForm({ ...form, senha: e.target.value })} />
          </label>
          <label>Departamento<input value={form.departamento} onChange={(e) => setForm({ ...form, departamento: e.target.value })} /></label>
          <button className="btn">{editando ? 'Salvar' : 'Cadastrar'}</button>
          {editando && <button type="button" className="btn btn-sec" onClick={() => { setEditando(null); setForm(PROFESSOR_VAZIO); }}>Cancelar</button>}
        </form>
        {!editando && <p className="suave">Sem senha informada, a senha inicial é <code>mudar123</code>.</p>}
      </section>

      <section className="cartao">
        <h2>Professores</h2>
        <table>
          <thead><tr><th>Nome</th><th>Login</th><th>Departamento</th><th /></tr></thead>
          <tbody>
            {itens.map((p) => (
              <tr key={p.id}>
                <td>{p.nome}</td>
                <td>{p.login}</td>
                <td>{p.departamento || '—'}</td>
                <td className="acoes">
                  <button className="btn btn-sec" onClick={() => { setEditando(p.id); setForm({ nome: p.nome, login: p.login, senha: '', departamento: p.departamento || '' }); }}>Editar</button>
                  <button className="btn btn-perigo" onClick={() => window.confirm('Excluir professor?') && executar(() => api.del(`/secretaria/professores/${p.id}`), 'Professor excluído.')}>Excluir</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {itens.length === 0 && <p className="vazio">Nenhum professor cadastrado.</p>}
      </section>
    </>
  );
}

const ALUNO_VAZIO = { nome: '', login: '', senha: '', numeroMatricula: '', cursoId: '' };

function Alunos() {
  const { itens, mensagem, executar } = useCadastro('/secretaria/alunos');
  const [cursos, setCursos] = useState([]);
  const [form, setForm] = useState(ALUNO_VAZIO);
  const [editando, setEditando] = useState(null);

  useEffect(() => {
    api.get('/secretaria/cursos').then(setCursos);
  }, []);

  async function salvar(e) {
    e.preventDefault();
    const ok = editando
      ? await executar(() => api.put(`/secretaria/alunos/${editando}`, form), 'Aluno atualizado.')
      : await executar(() => api.post('/secretaria/alunos', form), 'Aluno cadastrado.');
    if (ok) {
      setForm(ALUNO_VAZIO);
      setEditando(null);
    }
  }

  const nomeCurso = (id) => cursos.find((c) => c.id === id)?.nome || '—';

  return (
    <>
      <Mensagem mensagem={mensagem} />
      <section className="cartao">
        <h2>{editando ? 'Editar aluno' : 'Novo aluno'}</h2>
        <form className="form-linha" onSubmit={salvar}>
          <label>Nome<input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required /></label>
          <label>Login<input value={form.login} onChange={(e) => setForm({ ...form, login: e.target.value })} required /></label>
          <label>
            Senha {editando && <small>(vazio mantém)</small>}
            <input type="password" value={form.senha} onChange={(e) => setForm({ ...form, senha: e.target.value })} />
          </label>
          <label>Nº de matrícula<input value={form.numeroMatricula} onChange={(e) => setForm({ ...form, numeroMatricula: e.target.value })} required /></label>
          <label>
            Curso
            <select value={form.cursoId} onChange={(e) => setForm({ ...form, cursoId: e.target.value })} required>
              <option value="">Selecione</option>
              {cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
            </select>
          </label>
          <button className="btn">{editando ? 'Salvar' : 'Cadastrar'}</button>
          {editando && <button type="button" className="btn btn-sec" onClick={() => { setEditando(null); setForm(ALUNO_VAZIO); }}>Cancelar</button>}
        </form>
        {!editando && <p className="suave">Sem senha informada, a senha inicial é <code>mudar123</code>.</p>}
      </section>

      <section className="cartao">
        <h2>Alunos</h2>
        <table>
          <thead><tr><th>Matrícula</th><th>Nome</th><th>Login</th><th>Curso</th><th /></tr></thead>
          <tbody>
            {itens.map((a) => (
              <tr key={a.id}>
                <td>{a.numeroMatricula}</td>
                <td>{a.nome}</td>
                <td>{a.login}</td>
                <td>{nomeCurso(a.cursoId)}</td>
                <td className="acoes">
                  <button className="btn btn-sec" onClick={() => { setEditando(a.id); setForm({ nome: a.nome, login: a.login, senha: '', numeroMatricula: a.numeroMatricula, cursoId: a.cursoId }); }}>Editar</button>
                  <button className="btn btn-perigo" onClick={() => window.confirm('Excluir aluno?') && executar(() => api.del(`/secretaria/alunos/${a.id}`), 'Aluno excluído.')}>Excluir</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {itens.length === 0 && <p className="vazio">Nenhum aluno cadastrado.</p>}
      </section>
    </>
  );
}

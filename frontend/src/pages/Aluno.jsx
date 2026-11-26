import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';
import Mensagem from '../components/Mensagem.jsx';
import SeletorSemestre from '../components/SeletorSemestre.jsx';

const LIMITES = { OBRIGATORIA: 4, OPTATIVA: 2 };
const ROTULO_TIPO = { OBRIGATORIA: 'Obrigatória', OPTATIVA: 'Optativa' };
const ROTULO_STATUS = { ABERTA: 'Aberta', ATIVA: 'Confirmada', CANCELADA: 'Cancelada' };

const moeda = (valor) => Number(valor).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });

export default function Aluno() {
  const [semestre, setSemestre] = useState(null);
  const [disciplinas, setDisciplinas] = useState([]);
  const [matriculas, setMatriculas] = useState([]);
  const [cobranca, setCobranca] = useState(null);
  const [mensagem, setMensagem] = useState(null);

  const carregar = useCallback(async () => {
    if (!semestre) return;
    const id = encodeURIComponent(semestre.id);
    const [d, m, c] = await Promise.all([
      api.get(`/aluno/disciplinas?semestreId=${id}`),
      api.get(`/aluno/matriculas?semestreId=${id}`),
      api.get(`/aluno/cobranca?semestreId=${id}`),
    ]);
    setDisciplinas(d);
    setMatriculas(m);
    setCobranca(c);
  }, [semestre]);

  useEffect(() => {
    carregar().catch((e) => setMensagem({ tipo: 'erro', texto: e.message }));
  }, [carregar]);

  const contagem = (tipo) => matriculas.filter((m) => m.tipo === tipo).length;
  const idsMatriculados = new Set(matriculas.map((m) => m.disciplinaId));

  async function matricular(disciplina, tipo) {
    setMensagem(null);
    try {
      await api.post('/aluno/matriculas', { disciplinaId: disciplina.id, tipo });
      setMensagem({ tipo: 'ok', texto: `Matrícula em ${disciplina.nome} realizada.` });
      await carregar();
    } catch (e) {
      setMensagem({ tipo: 'erro', texto: e.message });
    }
  }

  async function cancelar(matricula) {
    setMensagem(null);
    try {
      await api.del(`/aluno/matriculas/${matricula.id}`);
      setMensagem({ tipo: 'ok', texto: `Matrícula em ${matricula.disciplinaNome} cancelada.` });
      await carregar();
    } catch (e) {
      setMensagem({ tipo: 'erro', texto: e.message });
    }
  }

  const periodoAberto = semestre?.periodoAberto;

  return (
    <>
      <div className="barra">
        <SeletorSemestre caminho="/aluno/semestres" valor={semestre?.id} aoMudar={setSemestre} />
        {semestre && (
          <span className={`selo ${periodoAberto ? 'selo-ok' : 'selo-neutro'}`}>
            {periodoAberto
              ? `Matrículas até ${new Date(semestre.fimMatricula + 'T00:00').toLocaleDateString('pt-BR')}`
              : 'Período de matrículas fechado'}
          </span>
        )}
      </div>

      <Mensagem mensagem={mensagem} />

      <section className="cartao">
        <h2>Minhas matrículas</h2>
        <p className="suave">
          Obrigatórias: {contagem('OBRIGATORIA')}/{LIMITES.OBRIGATORIA} · Optativas: {contagem('OPTATIVA')}/
          {LIMITES.OPTATIVA}
        </p>
        {matriculas.length === 0 ? (
          <p className="vazio">Você ainda não se matriculou em nenhuma disciplina neste semestre.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Código</th>
                <th>Disciplina</th>
                <th>Créditos</th>
                <th>Tipo</th>
                <th>Situação</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {matriculas.map((m) => (
                <tr key={m.id}>
                  <td>{m.disciplinaCodigo}</td>
                  <td>{m.disciplinaNome}</td>
                  <td>{m.creditos}</td>
                  <td>{ROTULO_TIPO[m.tipo]}</td>
                  <td>{ROTULO_STATUS[m.statusDisciplina]}</td>
                  <td className="acoes">
                    {periodoAberto && (
                      <button className="btn btn-perigo" onClick={() => cancelar(m)}>
                        Cancelar
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
        {cobranca && (
          <p className="cobranca">
            Cobrança do semestre: <strong>{moeda(cobranca.valorTotal)}</strong> ({cobranca.totalCreditos} créditos)
          </p>
        )}
      </section>

      <section className="cartao">
        <h2>Disciplinas ofertadas</h2>
        {disciplinas.length === 0 ? (
          <p className="vazio">Nenhuma disciplina ofertada para o seu curso neste semestre.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Código</th>
                <th>Disciplina</th>
                <th>Professor</th>
                <th>Vagas</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {disciplinas.map((d) => {
                const jaMatriculado = idsMatriculados.has(d.id);
                const disponivel = periodoAberto && d.status === 'ABERTA' && !d.inscricoesEncerradas;
                return (
                  <tr key={d.id}>
                    <td>{d.codigo}</td>
                    <td>{d.nome}</td>
                    <td>{d.professorNome || '—'}</td>
                    <td>
                      {d.inscritos}/{d.vagasMaximas}
                      {d.inscricoesEncerradas && <span className="selo selo-neutro">Lotada</span>}
                      {d.status === 'CANCELADA' && <span className="selo selo-erro">Cancelada</span>}
                    </td>
                    <td className="acoes">
                      {jaMatriculado ? (
                        <span className="suave">Matriculado</span>
                      ) : (
                        <>
                          <button
                            className="btn"
                            disabled={!disponivel}
                            onClick={() => matricular(d, 'OBRIGATORIA')}
                          >
                            Obrigatória
                          </button>
                          <button
                            className="btn btn-sec"
                            disabled={!disponivel}
                            onClick={() => matricular(d, 'OPTATIVA')}
                          >
                            Optativa
                          </button>
                        </>
                      )}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        )}
      </section>
    </>
  );
}

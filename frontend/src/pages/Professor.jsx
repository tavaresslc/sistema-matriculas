import { useEffect, useState } from 'react';
import { api } from '../api.js';
import Mensagem from '../components/Mensagem.jsx';
import SeletorSemestre from '../components/SeletorSemestre.jsx';

const ROTULO_TIPO = { OBRIGATORIA: 'Obrigatória', OPTATIVA: 'Optativa' };
const ROTULO_STATUS = { ABERTA: 'Matrículas abertas', ATIVA: 'Confirmada', CANCELADA: 'Cancelada' };

export default function Professor() {
  const [semestre, setSemestre] = useState(null);
  const [disciplinas, setDisciplinas] = useState([]);
  const [selecionada, setSelecionada] = useState(null);
  const [alunos, setAlunos] = useState([]);
  const [mensagem, setMensagem] = useState(null);

  useEffect(() => {
    if (!semestre) return;
    setSelecionada(null);
    setAlunos([]);
    api
      .get(`/professor/disciplinas?semestreId=${encodeURIComponent(semestre.id)}`)
      .then(setDisciplinas)
      .catch((e) => setMensagem({ tipo: 'erro', texto: e.message }));
  }, [semestre]);

  async function abrir(disciplina) {
    setSelecionada(disciplina);
    setMensagem(null);
    try {
      setAlunos(await api.get(`/professor/disciplinas/${disciplina.id}/alunos`));
    } catch (e) {
      setMensagem({ tipo: 'erro', texto: e.message });
    }
  }

  return (
    <>
      <div className="barra">
        <SeletorSemestre caminho="/professor/semestres" valor={semestre?.id} aoMudar={setSemestre} />
      </div>

      <Mensagem mensagem={mensagem} />

      <section className="cartao">
        <h2>Minhas disciplinas</h2>
        {disciplinas.length === 0 ? (
          <p className="vazio">Você não tem disciplinas neste semestre.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>Código</th>
                <th>Disciplina</th>
                <th>Situação</th>
                <th>Alunos</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {disciplinas.map((d) => (
                <tr key={d.id} className={selecionada?.id === d.id ? 'linha-ativa' : ''}>
                  <td>{d.codigo}</td>
                  <td>{d.nome}</td>
                  <td>{ROTULO_STATUS[d.status]}</td>
                  <td>{d.inscritos}</td>
                  <td className="acoes">
                    <button className="btn btn-sec" onClick={() => abrir(d)}>
                      Ver alunos
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      {selecionada && (
        <section className="cartao">
          <h2>
            Alunos matriculados em {selecionada.codigo} — {selecionada.nome}
          </h2>
          {alunos.length === 0 ? (
            <p className="vazio">Nenhum aluno matriculado até o momento.</p>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>Matrícula</th>
                  <th>Nome</th>
                  <th>Tipo</th>
                  <th>Inscrito em</th>
                </tr>
              </thead>
              <tbody>
                {alunos.map((a) => (
                  <tr key={a.alunoId}>
                    <td>{a.numeroMatricula}</td>
                    <td>{a.nome}</td>
                    <td>{ROTULO_TIPO[a.tipo]}</td>
                    <td>{new Date(a.dataHora).toLocaleString('pt-BR')}</td>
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

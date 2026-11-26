import { useSessao } from './sessao.jsx';
import Login from './pages/Login.jsx';
import Aluno from './pages/Aluno.jsx';
import Professor from './pages/Professor.jsx';
import Secretaria from './pages/Secretaria.jsx';

const TELAS = {
  ALUNO: Aluno,
  PROFESSOR: Professor,
  SECRETARIA: Secretaria,
};

const ROTULOS = {
  ALUNO: 'Aluno',
  PROFESSOR: 'Professor',
  SECRETARIA: 'Secretaria',
};

export default function App() {
  const { sessao, sair } = useSessao();

  if (!sessao) return <Login />;

  const Tela = TELAS[sessao.usuario.perfil];

  return (
    <div className="app">
      <header className="topo">
        <h1>Sistema de Matrículas</h1>
        <div className="topo-usuario">
          <span>
            {sessao.usuario.nome} · {ROTULOS[sessao.usuario.perfil]}
          </span>
          <button className="btn btn-sec" onClick={sair}>
            Sair
          </button>
        </div>
      </header>
      <main className="conteudo">{Tela ? <Tela usuario={sessao.usuario} /> : <p>Perfil desconhecido.</p>}</main>
    </div>
  );
}

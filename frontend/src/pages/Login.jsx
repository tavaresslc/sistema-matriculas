import { useState } from 'react';
import { useSessao } from '../sessao.jsx';

export default function Login() {
  const { entrar } = useSessao();
  const [login, setLogin] = useState('');
  const [senha, setSenha] = useState('');
  const [erro, setErro] = useState('');
  const [carregando, setCarregando] = useState(false);

  async function enviar(evento) {
    evento.preventDefault();
    setErro('');
    setCarregando(true);
    try {
      await entrar(login.trim(), senha);
    } catch (e) {
      setErro(e.message);
    } finally {
      setCarregando(false);
    }
  }

  return (
    <div className="login-tela">
      <form className="cartao login-form" onSubmit={enviar}>
        <h1>Sistema de Matrículas</h1>
        <p className="suave">Entre com seu usuário e senha.</p>

        <label>
          Usuário
          <input value={login} onChange={(e) => setLogin(e.target.value)} autoFocus required />
        </label>
        <label>
          Senha
          <input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required />
        </label>

        {erro && <div className="alerta alerta-erro">{erro}</div>}

        <button className="btn" disabled={carregando}>
          {carregando ? 'Entrando...' : 'Entrar'}
        </button>
      </form>
    </div>
  );
}

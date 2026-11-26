import { createContext, useCallback, useContext, useMemo, useState } from 'react';
import { api, gravarSessao, lerSessao } from './api.js';

const SessaoContext = createContext(null);

export function SessaoProvider({ children }) {
  const [sessao, setSessao] = useState(() => lerSessao());

  const entrar = useCallback(async (login, senha) => {
    const resposta = await api.post('/auth/login', { login, senha });
    gravarSessao(resposta);
    setSessao(resposta);
  }, []);

  const sair = useCallback(() => {
    gravarSessao(null);
    setSessao(null);
  }, []);

  const valor = useMemo(() => ({ sessao, entrar, sair }), [sessao, entrar, sair]);
  return <SessaoContext.Provider value={valor}>{children}</SessaoContext.Provider>;
}

export function useSessao() {
  return useContext(SessaoContext);
}

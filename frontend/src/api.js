const BASE = import.meta.env.VITE_API_URL || "http://localhost:8080/api";
const CHAVE = "matriculas.sessao";

export function lerSessao() {
  try {
    return JSON.parse(localStorage.getItem(CHAVE));
  } catch {
    return null;
  }
}

export function gravarSessao(sessao) {
  try {
    if (sessao) localStorage.setItem(CHAVE, JSON.stringify(sessao));
    else localStorage.removeItem(CHAVE);
  } catch {
    /* armazenamento indisponivel */
  }
}

export class ErroApi extends Error {
  constructor(status, mensagem) {
    super(mensagem);
    this.status = status;
  }
}

async function chamar(metodo, caminho, corpo) {
  const sessao = lerSessao();
  const cabecalhos = { "Content-Type": "application/json" };
  if (sessao?.token) cabecalhos.Authorization = `Bearer ${sessao.token}`;

  const resposta = await fetch(`${BASE}${caminho}`, {
    method: metodo,
    headers: cabecalhos,
    body: corpo === undefined ? undefined : JSON.stringify(corpo),
  });

  if (resposta.status === 204) return null;

  const texto = await resposta.text();
  const dados = texto ? JSON.parse(texto) : null;

  if (!resposta.ok) {
    if (resposta.status === 401 && sessao) {
      gravarSessao(null);
      window.location.reload();
    }
    throw new ErroApi(
      resposta.status,
      dados?.mensagem || "Erro ao comunicar com o servidor",
    );
  }
  return dados;
}

export const api = {
  get: (caminho) => chamar("GET", caminho),
  post: (caminho, corpo) => chamar("POST", caminho, corpo ?? {}),
  put: (caminho, corpo) => chamar("PUT", caminho, corpo),
  del: (caminho) => chamar("DELETE", caminho),
};

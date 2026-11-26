export default function Mensagem({ mensagem }) {
  if (!mensagem) return null;
  return <div className={`alerta alerta-${mensagem.tipo}`}>{mensagem.texto}</div>;
}

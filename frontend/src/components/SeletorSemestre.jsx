import { useEffect, useState } from 'react';
import { api } from '../api.js';

/**
 * Carrega os semestres de `caminho` e avisa o componente pai qual esta selecionado.
 */
export default function SeletorSemestre({ caminho, valor, aoMudar, recarregar }) {
  const [semestres, setSemestres] = useState([]);

  useEffect(() => {
    api.get(caminho).then((lista) => {
      setSemestres(lista);
      const atual = lista.find((s) => s.id === valor);
      aoMudar(atual || lista[0] || null);
    });
  }, [caminho, recarregar]);

  return (
    <label className="seletor">
      Semestre
      <select
        value={valor || ''}
        onChange={(e) => aoMudar(semestres.find((s) => s.id === e.target.value) || null)}
      >
        {semestres.map((s) => (
          <option key={s.id} value={s.id}>
            {s.rotulo}
            {s.periodoAberto ? ' (matrículas abertas)' : s.matriculasEncerradas ? ' (encerrado)' : ''}
          </option>
        ))}
      </select>
    </label>
  );
}

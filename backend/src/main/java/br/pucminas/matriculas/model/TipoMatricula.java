package br.pucminas.matriculas.model;

public enum TipoMatricula {
    /** Primeira opcao do aluno (limite de 4 por semestre). */
    OBRIGATORIA(4),
    /** Alternativa do aluno (limite de 2 por semestre). */
    OPTATIVA(2);

    private final int limite;

    TipoMatricula(int limite) {
        this.limite = limite;
    }

    public int getLimite() {
        return limite;
    }
}

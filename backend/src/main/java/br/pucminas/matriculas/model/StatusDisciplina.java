package br.pucminas.matriculas.model;

public enum StatusDisciplina {
    /** Periodo de matriculas em andamento. */
    ABERTA,
    /** Fechou o periodo com o minimo de alunos e vai ocorrer no semestre. */
    ATIVA,
    /** Fechou o periodo sem o minimo de alunos. */
    CANCELADA
}

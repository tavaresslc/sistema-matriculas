package br.pucminas.matriculas.exception;

public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String recurso) {
        super(recurso + " nao encontrado(a)");
    }
}

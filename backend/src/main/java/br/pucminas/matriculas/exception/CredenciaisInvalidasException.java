package br.pucminas.matriculas.exception;

public class CredenciaisInvalidasException extends RuntimeException {

    public CredenciaisInvalidasException() {
        super("Usuario ou senha invalidos");
    }
}

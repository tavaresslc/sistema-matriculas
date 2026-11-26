package br.pucminas.matriculas.exception;

/**
 * Violacao de uma regra do dominio (limite de vagas, periodo fechado etc.).
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}

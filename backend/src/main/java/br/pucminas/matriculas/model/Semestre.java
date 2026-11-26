package br.pucminas.matriculas.model;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Semestre letivo e seu periodo de matriculas.
 */
@Document(collection = "semestres")
public class Semestre {

    @Id
    private String id;
    private String rotulo;
    private LocalDate inicioMatricula;
    private LocalDate fimMatricula;
    private boolean matriculasEncerradas;

    public boolean periodoAberto(LocalDate hoje) {
        return !matriculasEncerradas
                && !hoje.isBefore(inicioMatricula)
                && !hoje.isAfter(fimMatricula);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRotulo() {
        return rotulo;
    }

    public void setRotulo(String rotulo) {
        this.rotulo = rotulo;
    }

    public LocalDate getInicioMatricula() {
        return inicioMatricula;
    }

    public void setInicioMatricula(LocalDate inicioMatricula) {
        this.inicioMatricula = inicioMatricula;
    }

    public LocalDate getFimMatricula() {
        return fimMatricula;
    }

    public void setFimMatricula(LocalDate fimMatricula) {
        this.fimMatricula = fimMatricula;
    }

    public boolean isMatriculasEncerradas() {
        return matriculasEncerradas;
    }

    public void setMatriculasEncerradas(boolean matriculasEncerradas) {
        this.matriculasEncerradas = matriculasEncerradas;
    }
}

package br.pucminas.matriculas.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class RegrasDeDominioTest {

    @Test
    void disciplinaPrecisaDeTresAlunosParaFicarAtiva() {
        Disciplina disciplina = new Disciplina();
        assertFalse(disciplina.atingiuMinimo(2));
        assertTrue(disciplina.atingiuMinimo(3));
    }

    @Test
    void inscricoesEncerramAoChegarEmSessentaAlunos() {
        Disciplina disciplina = new Disciplina();
        assertFalse(disciplina.inscricoesEncerradas(59));
        assertTrue(disciplina.inscricoesEncerradas(60));
    }

    @Test
    void limitesPorTipoDeMatricula() {
        assertEquals(4, TipoMatricula.OBRIGATORIA.getLimite());
        assertEquals(2, TipoMatricula.OPTATIVA.getLimite());
    }

    @Test
    void periodoDeMatriculaRespeitaDatasEEncerramento() {
        Semestre semestre = new Semestre();
        semestre.setInicioMatricula(LocalDate.of(2026, 8, 1));
        semestre.setFimMatricula(LocalDate.of(2026, 8, 31));

        assertFalse(semestre.periodoAberto(LocalDate.of(2026, 7, 31)));
        assertTrue(semestre.periodoAberto(LocalDate.of(2026, 8, 1)));
        assertTrue(semestre.periodoAberto(LocalDate.of(2026, 8, 31)));
        assertFalse(semestre.periodoAberto(LocalDate.of(2026, 9, 1)));

        semestre.setMatriculasEncerradas(true);
        assertFalse(semestre.periodoAberto(LocalDate.of(2026, 8, 15)));
    }

    @Test
    void cancelarMatriculaRegistraMotivo() {
        Matricula matricula = new Matricula();
        assertTrue(matricula.estaAtiva());
        matricula.cancelar("teste");
        assertFalse(matricula.estaAtiva());
        assertEquals("teste", matricula.getMotivoCancelamento());
    }
}

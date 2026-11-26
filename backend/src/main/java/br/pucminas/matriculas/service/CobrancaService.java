package br.pucminas.matriculas.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.repository.CobrancaRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;

/**
 * Mantem o registro que o sistema de cobrancas consome: disciplinas validas do aluno e valor devido.
 * Disciplinas canceladas por falta de alunos nao entram na conta.
 */
@Service
public class CobrancaService {

    private final CobrancaRepository cobrancas;
    private final MatriculaRepository matriculas;
    private final DisciplinaRepository disciplinas;
    private final BigDecimal valorPorCredito;
    private final Clock relogio;

    public CobrancaService(CobrancaRepository cobrancas, MatriculaRepository matriculas,
            DisciplinaRepository disciplinas, @Value("${matriculas.valor-por-credito:150.00}") BigDecimal valorPorCredito,
            Clock relogio) {
        this.cobrancas = cobrancas;
        this.matriculas = matriculas;
        this.disciplinas = disciplinas;
        this.valorPorCredito = valorPorCredito;
        this.relogio = relogio;
    }

    public Cobranca recalcular(String alunoId, String semestreId) {
        List<Matricula> ativas = matriculas.findByAlunoIdAndSemestreIdAndStatus(alunoId, semestreId,
                StatusMatricula.ATIVA);

        Cobranca cobranca = cobrancas.findByAlunoIdAndSemestreId(alunoId, semestreId).orElseGet(Cobranca::new);
        cobranca.setAlunoId(alunoId);
        cobranca.setSemestreId(semestreId);
        cobranca.getDisciplinaIds().clear();

        int creditos = 0;
        for (Matricula matricula : ativas) {
            Disciplina disciplina = disciplinas.findById(matricula.getDisciplinaId()).orElse(null);
            if (disciplina == null || disciplina.getStatus() == StatusDisciplina.CANCELADA) {
                continue;
            }
            cobranca.getDisciplinaIds().add(disciplina.getId());
            creditos += disciplina.getCreditos();
        }

        cobranca.setTotalCreditos(creditos);
        cobranca.setValorTotal(valorPorCredito.multiply(BigDecimal.valueOf(creditos)));
        cobranca.setAtualizadoEm(Instant.now(relogio));
        return cobrancas.save(cobranca);
    }

    public Cobranca buscar(String alunoId, String semestreId) {
        return cobrancas.findByAlunoIdAndSemestreId(alunoId, semestreId)
                .orElseGet(() -> recalcular(alunoId, semestreId));
    }
}

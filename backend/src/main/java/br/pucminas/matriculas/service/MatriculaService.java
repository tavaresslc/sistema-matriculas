package br.pucminas.matriculas.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.Dtos.MatriculaRequest;
import br.pucminas.matriculas.dto.Dtos.MatriculaResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Semestre;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.SemestreRepository;

@Service
public class MatriculaService {

    private final MatriculaRepository matriculas;
    private final DisciplinaRepository disciplinas;
    private final SemestreRepository semestres;
    private final AlunoRepository alunos;
    private final CobrancaService cobrancas;
    private final Clock relogio;

    public MatriculaService(MatriculaRepository matriculas, DisciplinaRepository disciplinas,
            SemestreRepository semestres, AlunoRepository alunos, CobrancaService cobrancas, Clock relogio) {
        this.matriculas = matriculas;
        this.disciplinas = disciplinas;
        this.semestres = semestres;
        this.alunos = alunos;
        this.cobrancas = cobrancas;
        this.relogio = relogio;
    }

    public MatriculaResponse matricular(String alunoId, MatriculaRequest pedido) {
        Aluno aluno = alunos.findById(alunoId).orElseThrow(() -> new RecursoNaoEncontradoException("Aluno"));
        Disciplina disciplina = disciplinas.findById(pedido.disciplinaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina"));
        Semestre semestre = semestres.findById(disciplina.getSemestreId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Semestre"));

        if (!semestre.periodoAberto(LocalDate.now(relogio))) {
            throw new RegraNegocioException("O periodo de matriculas deste semestre esta fechado");
        }
        if (disciplina.getStatus() != StatusDisciplina.ABERTA) {
            throw new RegraNegocioException("A disciplina nao aceita novas matriculas");
        }
        if (!disciplina.getCursoId().equals(aluno.getCursoId())) {
            throw new RegraNegocioException("A disciplina pertence a outro curso");
        }

        Matricula existente = matriculas.findByAlunoIdAndDisciplinaId(alunoId, disciplina.getId()).orElse(null);
        if (existente != null && existente.estaAtiva()) {
            throw new RegraNegocioException("Voce ja esta matriculado nesta disciplina");
        }

        long inscritos = matriculas.countByDisciplinaIdAndStatus(disciplina.getId(), StatusMatricula.ATIVA);
        if (disciplina.inscricoesEncerradas(inscritos)) {
            throw new RegraNegocioException("A disciplina atingiu o limite de " + Disciplina.MAXIMO_ALUNOS
                    + " alunos");
        }

        long usadas = matriculas.countByAlunoIdAndSemestreIdAndTipoAndStatus(alunoId, semestre.getId(),
                pedido.tipo(), StatusMatricula.ATIVA);
        if (usadas >= pedido.tipo().getLimite()) {
            throw new RegraNegocioException("Limite de " + pedido.tipo().getLimite()
                    + " disciplinas " + pedido.tipo().name().toLowerCase() + "s atingido");
        }

        Matricula nova = existente != null ? existente : new Matricula();
        nova.setAlunoId(alunoId);
        nova.setDisciplinaId(disciplina.getId());
        nova.setSemestreId(semestre.getId());
        nova.setTipo(pedido.tipo());
        nova.setStatus(StatusMatricula.ATIVA);
        nova.setMotivoCancelamento(null);
        nova.setDataHora(Instant.now(relogio));
        matriculas.save(nova);

        cobrancas.recalcular(alunoId, semestre.getId());
        return converter(nova, disciplina);
    }

    public void cancelar(String alunoId, String matriculaId) {
        Matricula matricula = matriculas.findById(matriculaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matricula"));
        if (!matricula.getAlunoId().equals(alunoId)) {
            throw new RecursoNaoEncontradoException("Matricula");
        }
        if (!matricula.estaAtiva()) {
            throw new RegraNegocioException("A matricula ja esta cancelada");
        }
        Semestre semestre = semestres.findById(matricula.getSemestreId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Semestre"));
        if (!semestre.periodoAberto(LocalDate.now(relogio))) {
            throw new RegraNegocioException("O cancelamento so e permitido durante o periodo de matriculas");
        }

        matricula.cancelar("Cancelada pelo aluno");
        matriculas.save(matricula);
        cobrancas.recalcular(alunoId, matricula.getSemestreId());
    }

    public List<MatriculaResponse> listarDoAluno(String alunoId, String semestreId) {
        return matriculas.findByAlunoIdAndSemestreIdAndStatus(alunoId, semestreId, StatusMatricula.ATIVA)
                .stream()
                .map(m -> disciplinas.findById(m.getDisciplinaId())
                        .map(d -> converter(m, d))
                        .orElse(null))
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    private MatriculaResponse converter(Matricula m, Disciplina d) {
        return new MatriculaResponse(m.getId(), d.getId(), d.getCodigo(), d.getNome(), d.getCreditos(),
                m.getTipo(), m.getStatus(), d.getStatus(), m.getSemestreId(), m.getDataHora());
    }
}

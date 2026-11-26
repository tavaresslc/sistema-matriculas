package br.pucminas.matriculas.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.Dtos.ResultadoEncerramento;
import br.pucminas.matriculas.dto.Dtos.SemestreRequest;
import br.pucminas.matriculas.dto.Dtos.SemestreResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Semestre;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.SemestreRepository;

@Service
public class SemestreService {

    private final SemestreRepository semestres;
    private final DisciplinaRepository disciplinas;
    private final MatriculaRepository matriculas;
    private final CobrancaService cobrancas;
    private final Clock relogio;

    public SemestreService(SemestreRepository semestres, DisciplinaRepository disciplinas,
            MatriculaRepository matriculas, CobrancaService cobrancas, Clock relogio) {
        this.semestres = semestres;
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
        this.cobrancas = cobrancas;
        this.relogio = relogio;
    }

    public List<SemestreResponse> listar() {
        LocalDate hoje = LocalDate.now(relogio);
        return semestres.findAllByOrderByInicioMatriculaDesc().stream()
                .map(s -> SemestreResponse.de(s, hoje))
                .toList();
    }

    public SemestreResponse criar(SemestreRequest pedido) {
        if (pedido.fimMatricula().isBefore(pedido.inicioMatricula())) {
            throw new RegraNegocioException("A data final nao pode ser anterior a inicial");
        }
        Semestre semestre = new Semestre();
        semestre.setRotulo(pedido.rotulo());
        semestre.setInicioMatricula(pedido.inicioMatricula());
        semestre.setFimMatricula(pedido.fimMatricula());
        return SemestreResponse.de(semestres.save(semestre), LocalDate.now(relogio));
    }

    public SemestreResponse atualizar(String id, SemestreRequest pedido) {
        Semestre semestre = buscar(id);
        if (pedido.fimMatricula().isBefore(pedido.inicioMatricula())) {
            throw new RegraNegocioException("A data final nao pode ser anterior a inicial");
        }
        semestre.setRotulo(pedido.rotulo());
        semestre.setInicioMatricula(pedido.inicioMatricula());
        semestre.setFimMatricula(pedido.fimMatricula());
        return SemestreResponse.de(semestres.save(semestre), LocalDate.now(relogio));
    }

    public void excluir(String id) {
        buscar(id);
        if (disciplinas.existsBySemestreId(id)) {
            throw new RegraNegocioException("Existem disciplinas neste semestre");
        }
        semestres.deleteById(id);
    }

    /**
     * Fecha o periodo de matriculas: disciplinas com menos de tres alunos sao canceladas,
     * as demais ficam ativas, e a cobranca de cada aluno afetado e recalculada.
     */
    public ResultadoEncerramento encerrar(String id) {
        Semestre semestre = buscar(id);
        if (semestre.isMatriculasEncerradas()) {
            throw new RegraNegocioException("As matriculas deste semestre ja foram encerradas");
        }

        List<String> cancelados = new ArrayList<>();
        int ativas = 0;
        List<String> alunosAfetados = new ArrayList<>();

        for (Disciplina disciplina : disciplinas.findBySemestreId(id)) {
            List<Matricula> inscritos = matriculas.findByDisciplinaIdAndStatus(disciplina.getId(),
                    StatusMatricula.ATIVA);
            if (disciplina.atingiuMinimo(inscritos.size())) {
                disciplina.setStatus(StatusDisciplina.ATIVA);
                ativas++;
            } else {
                disciplina.setStatus(StatusDisciplina.CANCELADA);
                cancelados.add(disciplina.getCodigo());
                inscritos.forEach(m -> alunosAfetados.add(m.getAlunoId()));
            }
            disciplinas.save(disciplina);
        }

        semestre.setMatriculasEncerradas(true);
        semestres.save(semestre);

        alunosAfetados.stream().distinct().forEach(alunoId -> cobrancas.recalcular(alunoId, id));
        return new ResultadoEncerramento(id, ativas, cancelados.size(), cancelados);
    }

    public Semestre buscar(String id) {
        return semestres.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Semestre"));
    }
}

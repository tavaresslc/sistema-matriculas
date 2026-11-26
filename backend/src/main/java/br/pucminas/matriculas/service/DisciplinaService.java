package br.pucminas.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.Dtos.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.Dtos.DisciplinaRequest;
import br.pucminas.matriculas.dto.Dtos.DisciplinaResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.SemestreRepository;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinas;
    private final CursoRepository cursos;
    private final SemestreRepository semestres;
    private final ProfessorRepository professores;
    private final MatriculaRepository matriculas;
    private final AlunoRepository alunos;

    public DisciplinaService(DisciplinaRepository disciplinas, CursoRepository cursos, SemestreRepository semestres,
            ProfessorRepository professores, MatriculaRepository matriculas, AlunoRepository alunos) {
        this.disciplinas = disciplinas;
        this.cursos = cursos;
        this.semestres = semestres;
        this.professores = professores;
        this.matriculas = matriculas;
        this.alunos = alunos;
    }

    public List<DisciplinaResponse> listar(String semestreId, String cursoId) {
        List<Disciplina> lista = cursoId == null || cursoId.isBlank()
                ? disciplinas.findBySemestreId(semestreId)
                : disciplinas.findBySemestreIdAndCursoId(semestreId, cursoId);
        return lista.stream().map(this::converter).toList();
    }

    public List<DisciplinaResponse> listarDoProfessor(String professorId, String semestreId) {
        return disciplinas.findByProfessorIdAndSemestreId(professorId, semestreId).stream()
                .map(this::converter)
                .toList();
    }

    public DisciplinaResponse criar(DisciplinaRequest pedido) {
        Disciplina disciplina = new Disciplina();
        preencher(disciplina, pedido);
        return converter(disciplinas.save(disciplina));
    }

    public DisciplinaResponse atualizar(String id, DisciplinaRequest pedido) {
        Disciplina disciplina = buscar(id);
        preencher(disciplina, pedido);
        return converter(disciplinas.save(disciplina));
    }

    public void excluir(String id) {
        buscar(id);
        if (matriculas.existsByDisciplinaId(id)) {
            throw new RegraNegocioException("A disciplina possui matriculas e nao pode ser excluida");
        }
        disciplinas.deleteById(id);
    }

    public List<AlunoMatriculadoResponse> alunosMatriculados(String disciplinaId, String professorId) {
        Disciplina disciplina = buscar(disciplinaId);
        if (professorId != null && !professorId.equals(disciplina.getProfessorId())) {
            throw new RecursoNaoEncontradoException("Disciplina");
        }
        return matriculas.findByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA).stream()
                .map(m -> {
                    Aluno aluno = alunos.findById(m.getAlunoId()).orElse(null);
                    return new AlunoMatriculadoResponse(m.getAlunoId(),
                            aluno != null ? aluno.getNome() : "-",
                            aluno != null ? aluno.getNumeroMatricula() : "-",
                            m.getTipo(), m.getDataHora());
                })
                .toList();
    }

    public Disciplina buscar(String id) {
        return disciplinas.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina"));
    }

    private void preencher(Disciplina disciplina, DisciplinaRequest pedido) {
        if (!cursos.existsById(pedido.cursoId())) {
            throw new RecursoNaoEncontradoException("Curso");
        }
        if (!semestres.existsById(pedido.semestreId())) {
            throw new RecursoNaoEncontradoException("Semestre");
        }
        if (pedido.professorId() != null && !pedido.professorId().isBlank()
                && !professores.existsById(pedido.professorId())) {
            throw new RecursoNaoEncontradoException("Professor");
        }
        disciplina.setCodigo(pedido.codigo());
        disciplina.setNome(pedido.nome());
        disciplina.setCreditos(pedido.creditos());
        disciplina.setCursoId(pedido.cursoId());
        disciplina.setSemestreId(pedido.semestreId());
        disciplina.setProfessorId(pedido.professorId() == null || pedido.professorId().isBlank()
                ? null : pedido.professorId());
    }

    private DisciplinaResponse converter(Disciplina d) {
        long inscritos = matriculas.countByDisciplinaIdAndStatus(d.getId(), StatusMatricula.ATIVA);
        String professorNome = d.getProfessorId() == null ? null
                : professores.findById(d.getProfessorId()).map(Professor::getNome).orElse(null);
        return new DisciplinaResponse(d.getId(), d.getCodigo(), d.getNome(), d.getCreditos(), d.getCursoId(),
                d.getSemestreId(), d.getProfessorId(), professorNome, d.getStatus(), inscritos,
                Disciplina.MAXIMO_ALUNOS, d.inscricoesEncerradas(inscritos));
    }
}

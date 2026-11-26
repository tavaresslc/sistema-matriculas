package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.Dtos.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.Dtos.AlunoRequest;
import br.pucminas.matriculas.dto.Dtos.AlunoResponse;
import br.pucminas.matriculas.dto.Dtos.CursoRequest;
import br.pucminas.matriculas.dto.Dtos.CursoResponse;
import br.pucminas.matriculas.dto.Dtos.DisciplinaRequest;
import br.pucminas.matriculas.dto.Dtos.DisciplinaResponse;
import br.pucminas.matriculas.dto.Dtos.ProfessorRequest;
import br.pucminas.matriculas.dto.Dtos.ProfessorResponse;
import br.pucminas.matriculas.dto.Dtos.ResultadoEncerramento;
import br.pucminas.matriculas.dto.Dtos.SemestreRequest;
import br.pucminas.matriculas.dto.Dtos.SemestreResponse;
import br.pucminas.matriculas.service.DisciplinaService;
import br.pucminas.matriculas.service.SemestreService;
import br.pucminas.matriculas.service.UsuarioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/secretaria")
public class SecretariaController {

    private final UsuarioService usuarios;
    private final SemestreService semestres;
    private final DisciplinaService disciplinas;

    public SecretariaController(UsuarioService usuarios, SemestreService semestres, DisciplinaService disciplinas) {
        this.usuarios = usuarios;
        this.semestres = semestres;
        this.disciplinas = disciplinas;
    }

    // ---------- cursos ----------

    @GetMapping("/cursos")
    public List<CursoResponse> cursos() {
        return usuarios.listarCursos();
    }

    @PostMapping("/cursos")
    @ResponseStatus(HttpStatus.CREATED)
    public CursoResponse criarCurso(@Valid @RequestBody CursoRequest pedido) {
        return usuarios.criarCurso(pedido);
    }

    @PutMapping("/cursos/{id}")
    public CursoResponse atualizarCurso(@PathVariable String id, @Valid @RequestBody CursoRequest pedido) {
        return usuarios.atualizarCurso(id, pedido);
    }

    @DeleteMapping("/cursos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirCurso(@PathVariable String id) {
        usuarios.excluirCurso(id);
    }

    // ---------- semestres ----------

    @GetMapping("/semestres")
    public List<SemestreResponse> semestres() {
        return semestres.listar();
    }

    @PostMapping("/semestres")
    @ResponseStatus(HttpStatus.CREATED)
    public SemestreResponse criarSemestre(@Valid @RequestBody SemestreRequest pedido) {
        return semestres.criar(pedido);
    }

    @PutMapping("/semestres/{id}")
    public SemestreResponse atualizarSemestre(@PathVariable String id, @Valid @RequestBody SemestreRequest pedido) {
        return semestres.atualizar(id, pedido);
    }

    @DeleteMapping("/semestres/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirSemestre(@PathVariable String id) {
        semestres.excluir(id);
    }

    @PostMapping("/semestres/{id}/encerrar")
    public ResultadoEncerramento encerrarSemestre(@PathVariable String id) {
        return semestres.encerrar(id);
    }

    // ---------- disciplinas ----------

    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> disciplinas(@RequestParam String semestreId,
            @RequestParam(required = false) String cursoId) {
        return disciplinas.listar(semestreId, cursoId);
    }

    @PostMapping("/disciplinas")
    @ResponseStatus(HttpStatus.CREATED)
    public DisciplinaResponse criarDisciplina(@Valid @RequestBody DisciplinaRequest pedido) {
        return disciplinas.criar(pedido);
    }

    @PutMapping("/disciplinas/{id}")
    public DisciplinaResponse atualizarDisciplina(@PathVariable String id,
            @Valid @RequestBody DisciplinaRequest pedido) {
        return disciplinas.atualizar(id, pedido);
    }

    @DeleteMapping("/disciplinas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirDisciplina(@PathVariable String id) {
        disciplinas.excluir(id);
    }

    @GetMapping("/disciplinas/{id}/alunos")
    public List<AlunoMatriculadoResponse> alunosDaDisciplina(@PathVariable String id) {
        return disciplinas.alunosMatriculados(id, null);
    }

    // ---------- alunos ----------

    @GetMapping("/alunos")
    public List<AlunoResponse> alunos() {
        return usuarios.listarAlunos();
    }

    @PostMapping("/alunos")
    @ResponseStatus(HttpStatus.CREATED)
    public AlunoResponse criarAluno(@Valid @RequestBody AlunoRequest pedido) {
        return usuarios.criarAluno(pedido);
    }

    @PutMapping("/alunos/{id}")
    public AlunoResponse atualizarAluno(@PathVariable String id, @Valid @RequestBody AlunoRequest pedido) {
        return usuarios.atualizarAluno(id, pedido);
    }

    @DeleteMapping("/alunos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirAluno(@PathVariable String id) {
        usuarios.excluirAluno(id);
    }

    // ---------- professores ----------

    @GetMapping("/professores")
    public List<ProfessorResponse> professores() {
        return usuarios.listarProfessores();
    }

    @PostMapping("/professores")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfessorResponse criarProfessor(@Valid @RequestBody ProfessorRequest pedido) {
        return usuarios.criarProfessor(pedido);
    }

    @PutMapping("/professores/{id}")
    public ProfessorResponse atualizarProfessor(@PathVariable String id,
            @Valid @RequestBody ProfessorRequest pedido) {
        return usuarios.atualizarProfessor(id, pedido);
    }

    @DeleteMapping("/professores/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirProfessor(@PathVariable String id) {
        usuarios.excluirProfessor(id);
    }
}

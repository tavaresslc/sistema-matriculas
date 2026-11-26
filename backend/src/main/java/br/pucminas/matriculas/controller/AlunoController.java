package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.Dtos.CobrancaResponse;
import br.pucminas.matriculas.dto.Dtos.DisciplinaResponse;
import br.pucminas.matriculas.dto.Dtos.MatriculaRequest;
import br.pucminas.matriculas.dto.Dtos.MatriculaResponse;
import br.pucminas.matriculas.dto.Dtos.SemestreResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.service.CobrancaService;
import br.pucminas.matriculas.service.DisciplinaService;
import br.pucminas.matriculas.service.MatriculaService;
import br.pucminas.matriculas.service.SemestreService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/aluno")
public class AlunoController {

    private final MatriculaService matriculas;
    private final DisciplinaService disciplinas;
    private final SemestreService semestres;
    private final CobrancaService cobrancas;
    private final AlunoRepository alunos;

    public AlunoController(MatriculaService matriculas, DisciplinaService disciplinas, SemestreService semestres,
            CobrancaService cobrancas, AlunoRepository alunos) {
        this.matriculas = matriculas;
        this.disciplinas = disciplinas;
        this.semestres = semestres;
        this.cobrancas = cobrancas;
        this.alunos = alunos;
    }

    @GetMapping("/semestres")
    public List<SemestreResponse> semestres() {
        return semestres.listar();
    }

    /** Disciplinas ofertadas no semestre para o curso do aluno logado. */
    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> disciplinas(@AuthenticationPrincipal Jwt jwt, @RequestParam String semestreId) {
        Aluno aluno = alunos.findById(jwt.getSubject())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno"));
        return disciplinas.listar(semestreId, aluno.getCursoId());
    }

    @GetMapping("/matriculas")
    public List<MatriculaResponse> minhasMatriculas(@AuthenticationPrincipal Jwt jwt,
            @RequestParam String semestreId) {
        return matriculas.listarDoAluno(jwt.getSubject(), semestreId);
    }

    @PostMapping("/matriculas")
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaResponse matricular(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody MatriculaRequest pedido) {
        return matriculas.matricular(jwt.getSubject(), pedido);
    }

    @DeleteMapping("/matriculas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        matriculas.cancelar(jwt.getSubject(), id);
    }

    @GetMapping("/cobranca")
    public CobrancaResponse cobranca(@AuthenticationPrincipal Jwt jwt, @RequestParam String semestreId) {
        return CobrancaResponse.de(cobrancas.buscar(jwt.getSubject(), semestreId));
    }
}

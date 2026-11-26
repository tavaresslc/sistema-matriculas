package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.Dtos.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.Dtos.DisciplinaResponse;
import br.pucminas.matriculas.dto.Dtos.SemestreResponse;
import br.pucminas.matriculas.service.DisciplinaService;
import br.pucminas.matriculas.service.SemestreService;

@RestController
@RequestMapping("/api/professor")
public class ProfessorController {

    private final DisciplinaService disciplinas;
    private final SemestreService semestres;

    public ProfessorController(DisciplinaService disciplinas, SemestreService semestres) {
        this.disciplinas = disciplinas;
        this.semestres = semestres;
    }

    @GetMapping("/semestres")
    public List<SemestreResponse> semestres() {
        return semestres.listar();
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> minhasDisciplinas(@AuthenticationPrincipal Jwt jwt,
            @RequestParam String semestreId) {
        return disciplinas.listarDoProfessor(jwt.getSubject(), semestreId);
    }

    @GetMapping("/disciplinas/{id}/alunos")
    public List<AlunoMatriculadoResponse> alunos(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return disciplinas.alunosMatriculados(id, jwt.getSubject());
    }
}

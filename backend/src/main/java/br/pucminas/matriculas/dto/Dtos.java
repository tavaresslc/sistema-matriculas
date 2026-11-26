package br.pucminas.matriculas.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Semestre;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.model.Usuario;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Objetos de entrada e saida da API.
 */
public final class Dtos {

    private Dtos() {
    }

    // ---------- autenticacao ----------

    public record LoginRequest(@NotBlank String login, @NotBlank String senha) {
    }

    public record UsuarioResponse(String id, String nome, String login, Perfil perfil, String cursoId) {

        public static UsuarioResponse de(Usuario usuario) {
            String cursoId = usuario instanceof Aluno aluno ? aluno.getCursoId() : null;
            return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getLogin(),
                    usuario.getPerfil(), cursoId);
        }
    }

    public record LoginResponse(String token, String tipo, UsuarioResponse usuario) {
    }

    // ---------- cursos ----------

    public record CursoRequest(@NotBlank String nome, @Min(1) int creditos) {
    }

    public record CursoResponse(String id, String nome, int creditos) {

        public static CursoResponse de(Curso curso) {
            return new CursoResponse(curso.getId(), curso.getNome(), curso.getCreditos());
        }
    }

    // ---------- semestres ----------

    public record SemestreRequest(@NotBlank String rotulo, @NotNull LocalDate inicioMatricula,
            @NotNull LocalDate fimMatricula) {
    }

    public record SemestreResponse(String id, String rotulo, LocalDate inicioMatricula, LocalDate fimMatricula,
            boolean matriculasEncerradas, boolean periodoAberto) {

        public static SemestreResponse de(Semestre semestre, LocalDate hoje) {
            return new SemestreResponse(semestre.getId(), semestre.getRotulo(), semestre.getInicioMatricula(),
                    semestre.getFimMatricula(), semestre.isMatriculasEncerradas(), semestre.periodoAberto(hoje));
        }
    }

    public record ResultadoEncerramento(String semestreId, int disciplinasAtivas, int disciplinasCanceladas,
            List<String> codigosCancelados) {
    }

    // ---------- disciplinas ----------

    public record DisciplinaRequest(@NotBlank String codigo, @NotBlank String nome, @Min(1) int creditos,
            @NotBlank String cursoId, @NotBlank String semestreId, String professorId) {
    }

    public record DisciplinaResponse(String id, String codigo, String nome, int creditos, String cursoId,
            String semestreId, String professorId, String professorNome, StatusDisciplina status, long inscritos,
            int vagasMaximas, boolean inscricoesEncerradas) {
    }

    public record AlunoMatriculadoResponse(String alunoId, String nome, String numeroMatricula,
            TipoMatricula tipo, Instant dataHora) {
    }

    // ---------- alunos e professores ----------

    public record AlunoRequest(@NotBlank String nome, @NotBlank String login, String senha,
            @NotBlank String numeroMatricula, @NotBlank String cursoId) {
    }

    public record AlunoResponse(String id, String nome, String login, String numeroMatricula, String cursoId,
            boolean ativo) {

        public static AlunoResponse de(Aluno aluno) {
            return new AlunoResponse(aluno.getId(), aluno.getNome(), aluno.getLogin(),
                    aluno.getNumeroMatricula(), aluno.getCursoId(), aluno.isAtivo());
        }
    }

    public record ProfessorRequest(@NotBlank String nome, @NotBlank String login, String senha,
            String departamento) {
    }

    public record ProfessorResponse(String id, String nome, String login, String departamento, boolean ativo) {

        public static ProfessorResponse de(Professor professor) {
            return new ProfessorResponse(professor.getId(), professor.getNome(), professor.getLogin(),
                    professor.getDepartamento(), professor.isAtivo());
        }
    }

    // ---------- matriculas e cobranca ----------

    public record MatriculaRequest(@NotBlank String disciplinaId, @NotNull TipoMatricula tipo) {
    }

    public record MatriculaResponse(String id, String disciplinaId, String disciplinaCodigo,
            String disciplinaNome, int creditos, TipoMatricula tipo, StatusMatricula status,
            StatusDisciplina statusDisciplina, String semestreId, Instant dataHora) {
    }

    public record CobrancaResponse(String semestreId, List<String> disciplinaIds, int totalCreditos,
            BigDecimal valorTotal, Instant atualizadoEm) {

        public static CobrancaResponse de(Cobranca cobranca) {
            return new CobrancaResponse(cobranca.getSemestreId(), cobranca.getDisciplinaIds(),
                    cobranca.getTotalCreditos(), cobranca.getValorTotal(), cobranca.getAtualizadoEm());
        }
    }

    // ---------- erros ----------

    public record ErroResponse(int status, String mensagem) {
    }
}

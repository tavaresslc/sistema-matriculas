package br.pucminas.matriculas.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.Dtos.AlunoRequest;
import br.pucminas.matriculas.dto.Dtos.AlunoResponse;
import br.pucminas.matriculas.dto.Dtos.CursoRequest;
import br.pucminas.matriculas.dto.Dtos.CursoResponse;
import br.pucminas.matriculas.dto.Dtos.ProfessorRequest;
import br.pucminas.matriculas.dto.Dtos.ProfessorResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.UsuarioRepository;

/**
 * Cadastros administrativos feitos pela secretaria: cursos, alunos e professores.
 */
@Service
public class UsuarioService {

    private static final String SENHA_INICIAL = "mudar123";

    private final UsuarioRepository usuarios;
    private final AlunoRepository alunos;
    private final ProfessorRepository professores;
    private final CursoRepository cursos;
    private final DisciplinaRepository disciplinas;
    private final MatriculaRepository matriculas;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, AlunoRepository alunos, ProfessorRepository professores,
            CursoRepository cursos, DisciplinaRepository disciplinas, MatriculaRepository matriculas,
            PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.alunos = alunos;
        this.professores = professores;
        this.cursos = cursos;
        this.disciplinas = disciplinas;
        this.matriculas = matriculas;
        this.encoder = encoder;
    }

    // ---------- cursos ----------

    public List<CursoResponse> listarCursos() {
        return cursos.findAll().stream().map(CursoResponse::de).toList();
    }

    public CursoResponse criarCurso(CursoRequest pedido) {
        Curso curso = new Curso();
        curso.setNome(pedido.nome());
        curso.setCreditos(pedido.creditos());
        return CursoResponse.de(cursos.save(curso));
    }

    public CursoResponse atualizarCurso(String id, CursoRequest pedido) {
        Curso curso = cursos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Curso"));
        curso.setNome(pedido.nome());
        curso.setCreditos(pedido.creditos());
        return CursoResponse.de(cursos.save(curso));
    }

    public void excluirCurso(String id) {
        if (!cursos.existsById(id)) {
            throw new RecursoNaoEncontradoException("Curso");
        }
        if (disciplinas.existsByCursoId(id) || alunos.existsByCursoId(id)) {
            throw new RegraNegocioException("O curso possui alunos ou disciplinas vinculados");
        }
        cursos.deleteById(id);
    }

    // ---------- alunos ----------

    public List<AlunoResponse> listarAlunos() {
        return alunos.findAll().stream().map(AlunoResponse::de).toList();
    }

    public AlunoResponse criarAluno(AlunoRequest pedido) {
        if (usuarios.existsByLogin(pedido.login())) {
            throw new RegraNegocioException("Login ja utilizado");
        }
        if (!cursos.existsById(pedido.cursoId())) {
            throw new RecursoNaoEncontradoException("Curso");
        }
        Aluno aluno = new Aluno();
        aluno.setNome(pedido.nome());
        aluno.setLogin(pedido.login());
        aluno.setSenhaHash(encoder.encode(senhaOuPadrao(pedido.senha())));
        aluno.setNumeroMatricula(pedido.numeroMatricula());
        aluno.setCursoId(pedido.cursoId());
        return AlunoResponse.de(alunos.save(aluno));
    }

    public AlunoResponse atualizarAluno(String id, AlunoRequest pedido) {
        Aluno aluno = alunos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Aluno"));
        if (!aluno.getLogin().equals(pedido.login()) && usuarios.existsByLogin(pedido.login())) {
            throw new RegraNegocioException("Login ja utilizado");
        }
        if (!cursos.existsById(pedido.cursoId())) {
            throw new RecursoNaoEncontradoException("Curso");
        }
        aluno.setNome(pedido.nome());
        aluno.setLogin(pedido.login());
        aluno.setNumeroMatricula(pedido.numeroMatricula());
        aluno.setCursoId(pedido.cursoId());
        if (pedido.senha() != null && !pedido.senha().isBlank()) {
            aluno.setSenhaHash(encoder.encode(pedido.senha()));
        }
        return AlunoResponse.de(alunos.save(aluno));
    }

    public void excluirAluno(String id) {
        if (!alunos.existsById(id)) {
            throw new RecursoNaoEncontradoException("Aluno");
        }
        if (matriculas.existsByAlunoId(id)) {
            throw new RegraNegocioException("O aluno possui matriculas registradas");
        }
        alunos.deleteById(id);
    }

    // ---------- professores ----------

    public List<ProfessorResponse> listarProfessores() {
        return professores.findAll().stream().map(ProfessorResponse::de).toList();
    }

    public ProfessorResponse criarProfessor(ProfessorRequest pedido) {
        if (usuarios.existsByLogin(pedido.login())) {
            throw new RegraNegocioException("Login ja utilizado");
        }
        Professor professor = new Professor();
        professor.setNome(pedido.nome());
        professor.setLogin(pedido.login());
        professor.setSenhaHash(encoder.encode(senhaOuPadrao(pedido.senha())));
        professor.setDepartamento(pedido.departamento());
        return ProfessorResponse.de(professores.save(professor));
    }

    public ProfessorResponse atualizarProfessor(String id, ProfessorRequest pedido) {
        Professor professor = professores.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor"));
        if (!professor.getLogin().equals(pedido.login()) && usuarios.existsByLogin(pedido.login())) {
            throw new RegraNegocioException("Login ja utilizado");
        }
        professor.setNome(pedido.nome());
        professor.setLogin(pedido.login());
        professor.setDepartamento(pedido.departamento());
        if (pedido.senha() != null && !pedido.senha().isBlank()) {
            professor.setSenhaHash(encoder.encode(pedido.senha()));
        }
        return ProfessorResponse.de(professores.save(professor));
    }

    public void excluirProfessor(String id) {
        if (!professores.existsById(id)) {
            throw new RecursoNaoEncontradoException("Professor");
        }
        if (disciplinas.existsByProfessorId(id)) {
            throw new RegraNegocioException("O professor esta vinculado a disciplinas");
        }
        professores.deleteById(id);
    }

    private String senhaOuPadrao(String senha) {
        return senha == null || senha.isBlank() ? SENHA_INICIAL : senha;
    }
}

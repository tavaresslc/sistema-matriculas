package br.pucminas.matriculas.config;

import java.time.LocalDate;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Secretaria;
import br.pucminas.matriculas.model.Semestre;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.SemestreRepository;
import br.pucminas.matriculas.repository.UsuarioRepository;

/**
 * Popula o banco com um cenario minimo para testar o sistema na primeira execucao.
 */
@Component
@ConditionalOnProperty(name = "app.seed.ativo", havingValue = "true")
public class DadosIniciais implements ApplicationRunner {

    private final UsuarioRepository usuarios;
    private final CursoRepository cursos;
    private final SemestreRepository semestres;
    private final DisciplinaRepository disciplinas;
    private final PasswordEncoder encoder;

    public DadosIniciais(UsuarioRepository usuarios, CursoRepository cursos, SemestreRepository semestres,
            DisciplinaRepository disciplinas, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.cursos = cursos;
        this.semestres = semestres;
        this.disciplinas = disciplinas;
        this.encoder = encoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarios.count() > 0) {
            return;
        }

        Secretaria secretaria = new Secretaria();
        secretaria.setNome("Secretaria Academica");
        secretaria.setLogin("secretaria");
        secretaria.setSenhaHash(encoder.encode("secretaria123"));
        usuarios.save(secretaria);

        Curso curso = new Curso();
        curso.setNome("Engenharia de Software");
        curso.setCreditos(240);
        curso = cursos.save(curso);

        Professor professor = new Professor();
        professor.setNome("Professor Exemplo");
        professor.setLogin("professor");
        professor.setSenhaHash(encoder.encode("professor123"));
        professor.setDepartamento("Informatica");
        professor = (Professor) usuarios.save(professor);

        Aluno aluno = new Aluno();
        aluno.setNome("Aluno Exemplo");
        aluno.setLogin("aluno");
        aluno.setSenhaHash(encoder.encode("aluno123"));
        aluno.setNumeroMatricula("2026001");
        aluno.setCursoId(curso.getId());
        usuarios.save(aluno);

        Semestre semestre = new Semestre();
        semestre.setRotulo("2026/2");
        semestre.setInicioMatricula(LocalDate.now().minusDays(7));
        semestre.setFimMatricula(LocalDate.now().plusDays(30));
        semestre = semestres.save(semestre);

        String[][] ofertas = {
                { "ESW101", "Algoritmos e Estruturas de Dados" },
                { "ESW102", "Banco de Dados" },
                { "ESW103", "Engenharia de Requisitos" },
                { "ESW104", "Arquitetura de Software" },
                { "ESW105", "Programacao Web" },
                { "ESW106", "Teste de Software" },
                { "ESW107", "Interface Humano-Computador" },
                { "ESW108", "Computacao em Nuvem" }
        };
        for (String[] oferta : ofertas) {
            Disciplina disciplina = new Disciplina();
            disciplina.setCodigo(oferta[0]);
            disciplina.setNome(oferta[1]);
            disciplina.setCreditos(4);
            disciplina.setCursoId(curso.getId());
            disciplina.setSemestreId(semestre.getId());
            disciplina.setProfessorId(professor.getId());
            disciplinas.save(disciplina);
        }
    }
}

package br.pucminas.matriculas.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Disciplina;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {

    List<Disciplina> findBySemestreId(String semestreId);

    List<Disciplina> findBySemestreIdAndCursoId(String semestreId, String cursoId);

    List<Disciplina> findByProfessorIdAndSemestreId(String professorId, String semestreId);

    boolean existsByCursoId(String cursoId);

    boolean existsBySemestreId(String semestreId);

    boolean existsByProfessorId(String professorId);
}

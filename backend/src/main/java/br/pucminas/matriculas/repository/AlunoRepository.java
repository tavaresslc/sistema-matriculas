package br.pucminas.matriculas.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Aluno;

public interface AlunoRepository extends MongoRepository<Aluno, String> {

    boolean existsByCursoId(String cursoId);
}

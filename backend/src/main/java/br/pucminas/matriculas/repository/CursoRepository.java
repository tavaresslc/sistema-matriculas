package br.pucminas.matriculas.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Curso;

public interface CursoRepository extends MongoRepository<Curso, String> {
}

package br.pucminas.matriculas.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Professor;

public interface ProfessorRepository extends MongoRepository<Professor, String> {
}

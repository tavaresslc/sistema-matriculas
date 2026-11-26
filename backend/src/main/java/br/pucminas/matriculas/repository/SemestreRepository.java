package br.pucminas.matriculas.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Semestre;

public interface SemestreRepository extends MongoRepository<Semestre, String> {

    List<Semestre> findAllByOrderByInicioMatriculaDesc();
}

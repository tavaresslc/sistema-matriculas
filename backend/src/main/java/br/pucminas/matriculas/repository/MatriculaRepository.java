package br.pucminas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {

    Optional<Matricula> findByAlunoIdAndDisciplinaId(String alunoId, String disciplinaId);

    List<Matricula> findByAlunoIdAndSemestreIdAndStatus(String alunoId, String semestreId, StatusMatricula status);

    List<Matricula> findByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);

    long countByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);

    long countByAlunoIdAndSemestreIdAndTipoAndStatus(String alunoId, String semestreId, TipoMatricula tipo,
            StatusMatricula status);

    boolean existsByDisciplinaId(String disciplinaId);

    boolean existsByAlunoId(String alunoId);
}

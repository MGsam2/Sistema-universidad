package edu.universidad.sistema.repository;

import edu.universidad.sistema.model.Profesor;
import edu.universidad.sistema.model.Seccion;
import edu.universidad.sistema.model.SeccionCursoHorario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeccionCursoHorarioRepository extends JpaRepository<SeccionCursoHorario, Long> {
    List<SeccionCursoHorario> findByProfesor(Profesor profesor);
    List<SeccionCursoHorario> findByProfesorIsNull();
    List<SeccionCursoHorario> findBySeccion(Seccion seccion);

}



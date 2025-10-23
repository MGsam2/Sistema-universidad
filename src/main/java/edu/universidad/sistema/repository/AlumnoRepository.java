package edu.universidad.sistema.repository;

import edu.universidad.sistema.model.Alumno;
import edu.universidad.sistema.model.Seccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlumnoRepository extends JpaRepository<Alumno, Long> {

    int countBySeccion(Seccion seccion);

    int countBySeccionAndSexo(Seccion seccion, String sexo);

    long countBySexo(String sexo);

    List<Alumno> findBySeccion(Seccion seccion);

}


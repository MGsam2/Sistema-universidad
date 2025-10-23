package edu.universidad.sistema.service;

import edu.universidad.sistema.model.Alumno;
import edu.universidad.sistema.model.AsignacionAlumno;
import edu.universidad.sistema.model.Seccion;
import edu.universidad.sistema.model.SeccionCursoHorario;
import edu.universidad.sistema.repository.AlumnoRepository;
import edu.universidad.sistema.repository.SeccionCursoHorarioRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class AlumnoAsignacionService {

    private final SeccionCursoHorarioRepository schRepo;


    public AlumnoAsignacionService(SeccionCursoHorarioRepository schRepo) {
        this.schRepo = schRepo;
    }

    public List<AsignacionAlumno> obtenerAsignaciones(Alumno alumno) {
        if (alumno.getSeccion() == null) return Collections.emptyList();

        List<SeccionCursoHorario> asignaciones = schRepo.findBySeccion(alumno.getSeccion());

        return asignaciones.stream()
                .map(sch -> new AsignacionAlumno(
                        sch.getCurso().getNombre(),
                        sch.getSeccion().getNombre(),
                        sch.getHorario().getRango()
                ))
                .toList();
    }




}

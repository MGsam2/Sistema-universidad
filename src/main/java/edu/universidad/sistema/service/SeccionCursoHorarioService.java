package edu.universidad.sistema.service;

import edu.universidad.sistema.model.AsignacionAlumno;
import edu.universidad.sistema.model.Alumno;
import edu.universidad.sistema.model.SeccionCursoHorario;
import edu.universidad.sistema.repository.SeccionCursoHorarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SeccionCursoHorarioService {

    private final SeccionCursoHorarioRepository repository;

    public SeccionCursoHorarioService(SeccionCursoHorarioRepository repository) {
        this.repository = repository;
    }

    public List<AsignacionAlumno> obtenerAsignacionesPorAlumno(Alumno alumno) {
        if (alumno.getSeccion() == null) return List.of();

        List<SeccionCursoHorario> asignaciones = repository.findBySeccion(alumno.getSeccion());
        return asignaciones.stream()
                .map(sch -> new AsignacionAlumno(
                        sch.getCurso().getNombre(),
                        sch.getSeccion().getNombre(),
                        sch.getHorario().getRango()
                ))
                .collect(Collectors.toList());
    }
}

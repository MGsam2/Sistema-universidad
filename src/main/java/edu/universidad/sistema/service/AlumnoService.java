package edu.universidad.sistema.service;

import edu.universidad.sistema.model.Alumno;
import edu.universidad.sistema.model.Seccion;
import edu.universidad.sistema.repository.AlumnoRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AlumnoService {

    private final AlumnoRepository alumnoRepository;

    public AlumnoService(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    public List<Alumno> listarTodos() {
        return alumnoRepository.findAll();
    }

    public Alumno guardar(Alumno alumno) {
        return alumnoRepository.save(alumno);
    }

    public void eliminar(Long id) {
        alumnoRepository.deleteById(id);
    }

    public Alumno obtenerPorId(Long id) {
        return alumnoRepository.findById(id).orElse(null);
    }

    public List<Alumno> listarPorSeccion(Seccion seccion) {
        return alumnoRepository.findBySeccion(seccion);
    }

}

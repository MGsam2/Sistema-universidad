package edu.universidad.sistema.service;

import edu.universidad.sistema.model.Alumno;
import edu.universidad.sistema.model.Seccion;
import edu.universidad.sistema.repository.SeccionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SeccionService {

    private final SeccionRepository seccionRepository;

    public SeccionService(SeccionRepository seccionRepository) {
        this.seccionRepository = seccionRepository;
    }

    public List<Seccion> listarTodas() {
        List<Seccion> secciones = seccionRepository.findAll();
        // Calcular cantidad de alumnos por sección
        for (Seccion s : secciones) {
            int cantidad = 0;
            if (s.getAula() != null) {
                // opcional: aquí puedes calcular algo con el aula
            }
            // contar alumnos asignados a la sección
            cantidad = (int) (s.getAlumnos() != null ? s.getAlumnos().size() : 0);
            s.setCantidadAlumnos(cantidad);
        }
        return secciones;
    }

    public Seccion guardar(Seccion seccion) {
        return seccionRepository.save(seccion);
    }

    public void eliminar(Long id) {
        seccionRepository.deleteById(id);
    }

    public Optional<Seccion> obtenerPorId(Long id) {
        return seccionRepository.findById(id);
    }
}


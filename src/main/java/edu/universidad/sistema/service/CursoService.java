package edu.universidad.sistema.service;

import edu.universidad.sistema.model.Curso;
import edu.universidad.sistema.repository.CursoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CursoService {

    private final CursoRepository cursoRepository;

    // Metodo mínimo y seguro para obtener todos los cursos
    public List<Curso> listarTodos() {
        return cursoRepository.findAll();
    }

    // Si más adelante necesitas agregar lógica de negocio, puedes agregar aquí
}


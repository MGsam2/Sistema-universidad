package edu.universidad.sistema.controller;

import edu.universidad.sistema.model.Alumno;
import edu.universidad.sistema.model.Profesor;
import edu.universidad.sistema.model.Seccion;
import edu.universidad.sistema.model.SeccionCursoHorario;
import edu.universidad.sistema.repository.SeccionCursoHorarioRepository;
import edu.universidad.sistema.service.AlumnoService;
import edu.universidad.sistema.service.ProfesorService;
import edu.universidad.sistema.service.SeccionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;


import jakarta.validation.Valid;

import java.util.List;

@Controller
@RequestMapping("/profesores")
public class ProfesorController {

    private final ProfesorService profesorService;
    private final SeccionCursoHorarioRepository seccionCursoHorarioRepository;
    private final SeccionService seccionService;
    private final AlumnoService alumnoService;


    public ProfesorController(ProfesorService profesorService, SeccionCursoHorarioRepository seccionCursoHorarioRepository, SeccionService seccionService,
                              AlumnoService alumnoService) {
        this.profesorService = profesorService;
        this.seccionCursoHorarioRepository = seccionCursoHorarioRepository;
        this.seccionService = seccionService;
        this.alumnoService = alumnoService;
    }

    @GetMapping
    public String listarProfesores(Model model) {
        model.addAttribute("profesores", profesorService.listarTodos());
        return "dashboard/profesores/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormulario(Model model) {
        model.addAttribute("profesor", new Profesor());
        return "dashboard/profesores/formulario";
    }

    @PostMapping
    public String guardarProfesor(@Valid @ModelAttribute Profesor profesor, BindingResult result) {
        if (result.hasErrors()) {
            return "dashboard/profesores/formulario";
        }
        profesorService.guardar(profesor);
        return "redirect:/profesores";
    }

    @GetMapping("/editar/{id}")
    public String editarProfesor(@PathVariable Long id, Model model) {
        Profesor profesor = profesorService.obtenerPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("ID de profesor inválido: " + id));
        model.addAttribute("profesor", profesor);
        return "dashboard/profesores/formulario";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarProfesor(@PathVariable Long id) {
        profesorService.eliminar(id);
        return "redirect:/profesores";
    }

    @GetMapping("/dashboard/{id}")
    public String dashboardProfesor(@PathVariable Long id, Model model) {
        // Obtener el profesor
        Profesor profesor = profesorService.obtenerPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Profesor no encontrado: " + id));

        // Traer los horarios y cursos asignados
        List<SeccionCursoHorario> cursos = seccionCursoHorarioRepository.findByProfesor(profesor);

        model.addAttribute("profesor", profesor);
        model.addAttribute("cursos", cursos);

        return "dashboard/profesores/dashboard";
    }

    @GetMapping("/seccion/{id}/alumnos")
    public String verAlumnos(@PathVariable Long id, Model model) {
        // Obtener la sección
        Seccion seccion = seccionService.obtenerPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Sección no encontrada: " + id));

        List<Alumno> alumnos = alumnoService.listarPorSeccion(seccion);

        model.addAttribute("seccion", seccion);
        model.addAttribute("alumnos", alumnos);

        return "dashboard/profesores/alumnos";
    }



}

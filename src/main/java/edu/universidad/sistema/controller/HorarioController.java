package edu.universidad.sistema.controller;

import edu.universidad.sistema.model.Curso;
import edu.universidad.sistema.model.Seccion;
import edu.universidad.sistema.service.BalanceoService;
import edu.universidad.sistema.service.CursoService;
import edu.universidad.sistema.service.HorarioService;
import edu.universidad.sistema.service.SeccionService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/horarios")
public class HorarioController {

    private final HorarioService horarioService;
    private final SeccionService seccionService;
    private final CursoService cursoService;

    public HorarioController(HorarioService horarioService,
                             SeccionService seccionService,
                             CursoService cursoService) {
        this.horarioService = horarioService;
        this.seccionService = seccionService;
        this.cursoService = cursoService;
    }

    @PostMapping("/asignar")
    public String asignarHorarios() {
        List<Seccion> secciones = seccionService.listarTodas();
        List<Curso> cursos = cursoService.listarTodos(); // 5 cursos
        horarioService.asignarHorarios(secciones, cursos);
        return "redirect:/aulas-secciones"; // O a la vista de secciones/horarios
    }
}


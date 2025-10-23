package edu.universidad.sistema.controller;

import edu.universidad.sistema.model.Curso;
import edu.universidad.sistema.model.Seccion;
import edu.universidad.sistema.model.SeccionCursoHorario;
import edu.universidad.sistema.repository.AlumnoRepository;
import edu.universidad.sistema.repository.CursoRepository;
import edu.universidad.sistema.service.AulaSeccionService;
import edu.universidad.sistema.service.HorarioService;
import edu.universidad.sistema.service.ProfesorAsignacionService;
import edu.universidad.sistema.service.SeccionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/aulas-secciones")
//@RequiredArgsConstructor
public class AulaSeccionController {

    private final AulaSeccionService aulaSeccionService;
    private final SeccionService seccionService;
    private final AlumnoRepository alumnoRepository;
    private final ProfesorAsignacionService profesorAsignacionService;
    private final HorarioService horarioService;
    private final CursoRepository cursoRepository;

    public AulaSeccionController(
            AulaSeccionService aulaSeccionService,
            SeccionService seccionService,
            AlumnoRepository alumnoRepository,
            ProfesorAsignacionService profesorAsignacionService,
            HorarioService horarioService,
            CursoRepository cursoRepository
    ) {
        this.aulaSeccionService = aulaSeccionService;
        this.seccionService = seccionService;
        this.alumnoRepository = alumnoRepository;
        this.profesorAsignacionService = profesorAsignacionService;
        this.horarioService = horarioService;
        this.cursoRepository = cursoRepository;
    }



    @GetMapping
    public String verAulasSecciones(Model model) {
        List<Seccion> secciones = aulaSeccionService.listarSecciones();
        model.addAttribute("secciones", secciones);
        return "dashboard/aulas-secciones/lista";
    }

    @PostMapping("/asignar")
    public String asignarAulas() {
        aulaSeccionService.asignarAulasAutomaticamente();
        return "redirect:/aulas-secciones";
    }

    @GetMapping("/listacoordinador")
    public String verAulasSeccionescoordi(Model model) {
        List<Seccion> secciones = aulaSeccionService.listarSecciones();
        model.addAttribute("secciones", secciones);
        return "dashboard/aulas-secciones/listacoordinador";
    }

}


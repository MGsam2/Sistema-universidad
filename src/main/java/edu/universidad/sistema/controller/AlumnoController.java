package edu.universidad.sistema.controller;

import edu.universidad.sistema.model.Alumno;
import edu.universidad.sistema.model.AsignacionAlumno;
import edu.universidad.sistema.service.AlumnoAsignacionService;
import edu.universidad.sistema.service.AlumnoService;
import edu.universidad.sistema.service.SeccionCursoHorarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/alumnos")
public class AlumnoController {

    private final AlumnoService alumnoService;
    private final SeccionCursoHorarioService seccionCursoHorarioService;

    public AlumnoController(AlumnoService alumnoService, SeccionCursoHorarioService seccionCursoHorarioService) {
        this.alumnoService = alumnoService;
        this.seccionCursoHorarioService = seccionCursoHorarioService;
    }

    @GetMapping
    public String listarAlumnos(Model model) {
        model.addAttribute("alumnos", alumnoService.listarTodos());

        var alumnos = alumnoService.listarTodos();
        model.addAttribute("alumnos", alumnos);

        // Totales para las tarjetas
        long totalAlumnos = alumnos.size();
        long totalHombres = alumnos.stream().filter(a -> "H".equalsIgnoreCase(a.getSexo())).count();
        long totalMujeres = alumnos.stream().filter(a -> "M".equalsIgnoreCase(a.getSexo())).count();

        model.addAttribute("totalAlumnos", totalAlumnos);
        model.addAttribute("totalHombres", totalHombres);
        model.addAttribute("totalMujeres", totalMujeres);

        return "dashboard/alumnos/lista";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("alumno", new Alumno());
        return "dashboard/alumnos/formulario";
    }

    @PostMapping
    public String guardarAlumno(@ModelAttribute("alumno") Alumno alumno) {
        alumnoService.guardar(alumno);
        return "redirect:/alumnos";
    }

    @GetMapping("/editar/{id}")
    public String editarAlumno(@PathVariable Long id, Model model) {
        Alumno alumno = alumnoService.obtenerPorId(id);
        model.addAttribute("alumno", alumno);
        return "dashboard/alumnos/formulario";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarAlumno(@PathVariable Long id) {
        alumnoService.eliminar(id);
        return "redirect:/alumnos";
    }

    @GetMapping("/lista")
    public String listaCoordinador(Model model) {
        model.addAttribute("alumnos", alumnoService.listarTodos());

        //var alumnos = alumnoService.listarTodos();
        //model.addAttribute("alumnos", alumnos);

        List<Alumno> alumnos = alumnoService.listarTodos();
        model.addAttribute("alumnos", alumnos);

        // Crear un mapa de asignaciones por alumno
        Map<Long, List<AsignacionAlumno>> asignacionesPorAlumno = new HashMap<>();
        for (Alumno alumno : alumnos) {
            List<AsignacionAlumno> asignaciones = seccionCursoHorarioService.obtenerAsignacionesPorAlumno(alumno);
            asignacionesPorAlumno.put(alumno.getId(), asignaciones);
        }
        model.addAttribute("asignacionesPorAlumno", asignacionesPorAlumno);

        // Totales para las tarjetas
        long totalAlumnos = alumnos.size();
        long totalHombres = alumnos.stream().filter(a -> "H".equalsIgnoreCase(a.getSexo())).count();
        long totalMujeres = alumnos.stream().filter(a -> "M".equalsIgnoreCase(a.getSexo())).count();

        model.addAttribute("totalAlumnos", totalAlumnos);
        model.addAttribute("totalHombres", totalHombres);
        model.addAttribute("totalMujeres", totalMujeres);



        return "dashboard/alumnos/listacoordinador"; // Thymeleaf buscará este HTML
    }

    @GetMapping("/asignaciones/{id}")
    @ResponseBody
    public List<AsignacionAlumno> obtenerAsignacionesPorAlumno(@PathVariable Long id) {
        Alumno alumno = alumnoService.obtenerPorId(id);
        return seccionCursoHorarioService.obtenerAsignacionesPorAlumno(alumno);
    }



}

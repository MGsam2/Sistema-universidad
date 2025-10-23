package edu.universidad.sistema.controller;

import edu.universidad.sistema.model.Seccion;
import edu.universidad.sistema.model.SeccionCursoHorario;
import edu.universidad.sistema.repository.AlumnoRepository;
import edu.universidad.sistema.repository.SeccionRepository;
import edu.universidad.sistema.service.HorarioService;
import edu.universidad.sistema.service.ProfesorAsignacionService;
import edu.universidad.sistema.service.SeccionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/asignarprofesor")
public class ProfesorAsignacionController {

    private final SeccionService seccionService;

    @Autowired
    private ProfesorAsignacionService profesorAsignacionService;

    @Autowired
    private SeccionRepository seccionRepository;
    @Autowired
    private HorarioService horarioService;

    @Autowired
    private final AlumnoRepository alumnoRepository;

    public ProfesorAsignacionController(SeccionService seccionService, AlumnoRepository alumnoRepository) {
        this.seccionService = seccionService;
        this.alumnoRepository = alumnoRepository;
    }

    @PostMapping("/asignar")
    public String asignarProfesores(Model model) {
        // Ejecutar asignación automática
        String resultado = profesorAsignacionService.asignarProfesoresAutomaticamente();

        List<Seccion> secciones = seccionService.listarTodas();

        for (Seccion seccion : secciones) {
            int total = alumnoRepository.countBySeccion(seccion);
            int hombres = alumnoRepository.countBySeccionAndSexo(seccion, "H");
            int mujeres = alumnoRepository.countBySeccionAndSexo(seccion, "M");

            seccion.setCantidadAlumnos(total);
            seccion.setCantidadHombres(hombres);
            seccion.setCantidadMujeres(mujeres);
        }

        // Obtener las asignaciones generadas
        List<SeccionCursoHorario> profesoresAsignados = profesorAsignacionService.obtenerAsignaciones();


        // Agregar datos al modelo
        model.addAttribute("mensaje", resultado);
        model.addAttribute("secciones", secciones);
        model.addAttribute("profesoresAsignados", profesoresAsignados);

        // Mostrar en la misma vista
        //return "redirect:/aulas-secciones";
        return "dashboard/aulas-secciones/lista.html";
    }

    @GetMapping("/lista")
    public ModelAndView listarAsignaciones() throws JsonProcessingException {
        List<SeccionCursoHorario> profesoresAsignados = profesorAsignacionService.obtenerAsignaciones();
        List<Seccion> secciones = seccionRepository.findAll();

        ObjectMapper mapper = new ObjectMapper();
        String asignacionesJson = mapper.writeValueAsString(profesoresAsignados);

        ModelAndView mv = new ModelAndView("dashboard/aulas-secciones/lista");
        mv.addObject("secciones", secciones);
        mv.addObject("profesoresAsignados", profesoresAsignados);
        mv.addObject("asignacionesJson", asignacionesJson);

        return mv;
    }

    @PostMapping("/asignarcoordinador")
    public String asignarProfesorescordi(Model model) {
        // Ejecutar asignación automática
        String resultado = profesorAsignacionService.asignarProfesoresAutomaticamente();

        List<Seccion> secciones = seccionService.listarTodas();

        for (Seccion seccion : secciones) {
            int total = alumnoRepository.countBySeccion(seccion);
            int hombres = alumnoRepository.countBySeccionAndSexo(seccion, "H");
            int mujeres = alumnoRepository.countBySeccionAndSexo(seccion, "M");

            seccion.setCantidadAlumnos(total);
            seccion.setCantidadHombres(hombres);
            seccion.setCantidadMujeres(mujeres);
        }

        // Obtener las asignaciones generadas
        List<SeccionCursoHorario> profesoresAsignados = profesorAsignacionService.obtenerAsignaciones();


        // Agregar datos al modelo
        model.addAttribute("mensaje", resultado);
        model.addAttribute("secciones", secciones);
        model.addAttribute("profesoresAsignados", profesoresAsignados);

        // Mostrar en la misma vista
        return "dashboard/aulas-secciones/listacoordinador.html";
    }


}



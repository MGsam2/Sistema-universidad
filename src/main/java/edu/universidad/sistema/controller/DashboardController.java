package edu.universidad.sistema.controller;

import edu.universidad.sistema.model.Seccion;
import edu.universidad.sistema.repository.AlumnoRepository;
import edu.universidad.sistema.repository.ProfesorRepository;
import edu.universidad.sistema.repository.SeccionRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.*;
import java.util.stream.Collectors;

@Controller
public class DashboardController {

    private final AlumnoRepository alumnoRepository;
    private final SeccionRepository seccionRepository;
    private final ProfesorRepository profesorRepository;

    public DashboardController(AlumnoRepository alumnoRepository,
                               SeccionRepository seccionRepository,
                               ProfesorRepository profesorRepository) {
        this.alumnoRepository = alumnoRepository;
        this.seccionRepository = seccionRepository;
        this.profesorRepository = profesorRepository;
    }

    @GetMapping("/dashboard")
    public String mostrarDashboard(Model model) {

        // Total alumnos y por sexo
        long totalAlumnos = alumnoRepository.count();
        long hombres = alumnoRepository.countBySexo("H");
        long mujeres = alumnoRepository.countBySexo("M");

        // Total secciones y promedio alumnos por sección
        long totalSecciones = seccionRepository.count();
        double promedioAlumnos = totalSecciones > 0 ? (double) totalAlumnos / totalSecciones : 0;

        // Total profesores
        long totalProfesores = profesorRepository.count();

        // Distribución de alumnos por sección
        Map<String, Integer> alumnosPorSeccion = new LinkedHashMap<>();
        List<Seccion> secciones = seccionRepository.findAll();
        for (Seccion s : secciones) {
            int total = alumnoRepository.countBySeccion(s);
            alumnosPorSeccion.put(s.getNombre(), total);
        }

        List<String> nombresSecciones = new ArrayList<>(alumnosPorSeccion.keySet());
        List<Integer> totalesAlumnos = new ArrayList<>(alumnosPorSeccion.values());



        // Pasar datos al modelo
        model.addAttribute("totalAlumnos", totalAlumnos);
        model.addAttribute("hombres", hombres);
        model.addAttribute("mujeres", mujeres);
        model.addAttribute("totalSecciones", totalSecciones);
        model.addAttribute("promedioAlumnos", promedioAlumnos);
        model.addAttribute("totalProfesores", totalProfesores);
        model.addAttribute("alumnosPorSeccion", alumnosPorSeccion);

        return "dashboard";
    }

    @GetMapping("/dashboard/datos")
    @ResponseBody
    public Map<String, Object> obtenerDatos() {

        Map<String, Integer> hombresPorSeccion = new LinkedHashMap<>();
        Map<String, Integer> mujeresPorSeccion = new LinkedHashMap<>();

        List<Seccion> secciones = seccionRepository.findAll();
        for (Seccion s : secciones) {
            int hombres = alumnoRepository.countBySeccionAndSexo(s, "H"); // suponiendo que "H" es masculino
            int mujeres = alumnoRepository.countBySeccionAndSexo(s, "M"); // suponiendo que "M" es femenino

            hombresPorSeccion.put(s.getNombre(), hombres);
            mujeresPorSeccion.put(s.getNombre(), mujeres);
        }

        List<String> nombresSecciones = new ArrayList<>(hombresPorSeccion.keySet());
        List<Integer> hombres = nombresSecciones.stream().map(hombresPorSeccion::get).collect(Collectors.toList());
        List<Integer> mujeres = nombresSecciones.stream().map(mujeresPorSeccion::get).collect(Collectors.toList());

        Map<String, Object> datos = new HashMap<>();
        datos.put("secciones", nombresSecciones);
        datos.put("hombres", hombres);
        datos.put("mujeres", mujeres);

        return datos;
    }



}


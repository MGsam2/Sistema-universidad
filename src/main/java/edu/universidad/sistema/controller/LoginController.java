package edu.universidad.sistema.controller;

import edu.universidad.sistema.model.Profesor;
import edu.universidad.sistema.model.Usuario;
import edu.universidad.sistema.repository.AlumnoRepository;
import edu.universidad.sistema.repository.ProfesorRepository;
import edu.universidad.sistema.repository.SeccionRepository;
import edu.universidad.sistema.repository.UsuarioRepository;
import edu.universidad.sistema.service.ProfesorService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    private final UsuarioRepository usuarioRepository;
    private final AlumnoRepository alumnoRepository;
    private final SeccionRepository seccionRepository;
    private final ProfesorRepository profesorRepository;
    private final ProfesorService profesorService;

    public LoginController(UsuarioRepository usuarioRepository, AlumnoRepository alumnoRepository,
                           SeccionRepository seccionRepository,
                           ProfesorRepository profesorRepository,ProfesorService profesorService) {
        this.usuarioRepository = usuarioRepository;
        this.alumnoRepository = alumnoRepository;
        this.seccionRepository = seccionRepository;
        this.profesorRepository = profesorRepository;
        this.profesorService = profesorService;
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String loginSubmit(@RequestParam String username,
                              @RequestParam String password,
                              HttpSession session,
                              Model model) {

        Usuario usuario = usuarioRepository.findByUsername(username);

        if (usuario != null && usuario.getPassword().equals(password)) {
            session.setAttribute("usuarioLogeado", usuario);
            session.setAttribute("rol", usuario.getRol());

            switch (usuario.getRol()) {
                case "ADMIN":
                    return "redirect:/dashboard/admin";
                case "COORDINADOR":
                    return "redirect:/dashboard/coordinador";
                case "PROFESOR":
                    return "redirect:/dashboard/profesor";
                default:
                    return "redirect:/login?denied";
            }
        } else {
            model.addAttribute("error", "Usuario o contraseña incorrectos");
            return "login";
        }
    }

    // DASHBOARD ADMIN
    @GetMapping("/dashboard/admin")
    public String adminDashboard(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogeado");

        // Verificar si hay sesión activa
        if (usuario == null) {
            return "redirect:/login";
        }

        // Enviar datos del usuario al dashboard
        model.addAttribute("usuario", usuario);
        model.addAttribute("rol", usuario.getRol());

        // Estadísticas
        long totalAlumnos = alumnoRepository.count();
        long hombres = alumnoRepository.countBySexo("H");
        long mujeres = alumnoRepository.countBySexo("M");
        long totalProfesores = profesorRepository.count();
        long totalSecciones = seccionRepository.count();

        double promedioAlumnos = totalSecciones > 0 ? (double) totalAlumnos / totalSecciones : 0;

        model.addAttribute("totalAlumnos", totalAlumnos);
        model.addAttribute("hombres", hombres);
        model.addAttribute("mujeres", mujeres);
        model.addAttribute("totalProfesores", totalProfesores);
        model.addAttribute("totalSecciones", totalSecciones);
        model.addAttribute("promedioAlumnos", promedioAlumnos);

        return "dashboard"; // tu HTML dashboard principal
    }

    // DASHBOARD COORDINADOR
    @GetMapping("/dashboard/coordinador")
    public String coordinadorDashboard(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogeado");

        if (usuario == null) {
            return "redirect:/login";
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("rol", usuario.getRol());

        // Estadísticas
        long totalAlumnos = alumnoRepository.count();
        long hombres = alumnoRepository.countBySexo("H");
        long mujeres = alumnoRepository.countBySexo("M");
        long totalProfesores = profesorRepository.count();
        long totalSecciones = seccionRepository.count();

        double promedioAlumnos = totalSecciones > 0 ? (double) totalAlumnos / totalSecciones : 0;

        model.addAttribute("totalAlumnos", totalAlumnos);
        model.addAttribute("hombres", hombres);
        model.addAttribute("mujeres", mujeres);
        model.addAttribute("totalProfesores", totalProfesores);
        model.addAttribute("totalSecciones", totalSecciones);
        model.addAttribute("promedioAlumnos", promedioAlumnos);

        return "dashboard-coordinador";
    }

    // DASHBOARD PROFESOR
    @GetMapping("/dashboard/profesor")
    public String profesorDashboard(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogeado");

        if (usuario == null) {
            return "redirect:/login";
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("rol", usuario.getRol());

        Long profesorId = usuario.getProfesor().getId(); // Esto es tu ID de profesor
        if (profesorId == null) {
            model.addAttribute("error", "No se encontró el ID del profesor.");
            return "redirect:/login";
        }

        // 🔹 Obtener todos los datos del profesor usando el service
        Profesor profesor = profesorService.obtenerPorId(profesorId).orElse(null);
        if (profesor == null) {
            model.addAttribute("error", "No se encontró el perfil del profesor.");
        }
        model.addAttribute("profesor", profesor);

        // Estadísticas
        long totalAlumnos = alumnoRepository.count();
        long hombres = alumnoRepository.countBySexo("H");
        long mujeres = alumnoRepository.countBySexo("M");
        long totalProfesores = profesorRepository.count();
        long totalSecciones = seccionRepository.count();

        double promedioAlumnos = totalSecciones > 0 ? (double) totalAlumnos / totalSecciones : 0;

        model.addAttribute("totalAlumnos", totalAlumnos);
        model.addAttribute("hombres", hombres);
        model.addAttribute("mujeres", mujeres);
        model.addAttribute("totalProfesores", totalProfesores);
        model.addAttribute("totalSecciones", totalSecciones);
        model.addAttribute("promedioAlumnos", promedioAlumnos);


        return "dashboard-profesor";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}


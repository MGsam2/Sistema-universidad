package edu.universidad.sistema.controller;

import edu.universidad.sistema.service.AlumnoCsvService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/alumnos")
public class AlumnoCsvController {

    private final AlumnoCsvService alumnoCsvService;

    public AlumnoCsvController(AlumnoCsvService alumnoCsvService) {
        this.alumnoCsvService = alumnoCsvService;
    }

    @PostMapping("/cargar-csv")
    public String cargarCsv(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("mensaje", "Por favor selecciona un archivo CSV válido.");
            return "dashboard/alumnos/lista";
        }

        try {
            alumnoCsvService.cargarDesdeCsv(file);
            redirectAttributes.addFlashAttribute("mensaje", "Archivo cargado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error al cargar el archivo: " + e.getMessage());
        }

        return "redirect:/alumnos";
    }
}

package edu.universidad.sistema.controller;

import edu.universidad.sistema.service.BalanceoService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BalanceoController {

    private final BalanceoService balanceoService;

    public BalanceoController(BalanceoService balanceoService) {
        this.balanceoService = balanceoService;
    }

    @GetMapping("/balancear")
    public String balancear() {
        balanceoService.balancearAlumnos();
        return "redirect:/alumnos";
    }

}

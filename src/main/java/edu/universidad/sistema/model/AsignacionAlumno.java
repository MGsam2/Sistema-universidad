package edu.universidad.sistema.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AsignacionAlumno {
    private String curso;
    private String seccion;
    private String horario;
}

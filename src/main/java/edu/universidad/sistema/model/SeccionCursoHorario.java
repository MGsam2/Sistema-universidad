package edu.universidad.sistema.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeccionCursoHorario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "seccion_id", nullable = false)
    private Seccion seccion;

    @ManyToOne
    private Curso curso;

    @ManyToOne
    private Horario horario;

    @ManyToOne
    @JoinColumn(name = "profesor_id")
    private Profesor profesor;
}

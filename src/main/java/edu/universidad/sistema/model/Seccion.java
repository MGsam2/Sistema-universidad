package edu.universidad.sistema.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Seccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre; // Ejemplo: "A", "B", "C"
    private int capacidadMaxima = 25;

    @Transient
    private int cantidadAlumnos = 0; // Total alumnos en la sección

    @Transient
    private int cantidadHombres = 0; // Solo para mostrar en vista

    @Transient
    private int cantidadMujeres = 0; // Solo para mostrar en vista

    @ManyToOne
    @JoinColumn(name = "aula_id")
    private Aula aula;

    @OneToMany(mappedBy = "seccion")
    //private List<Alumno> alumnos;
    private List<Alumno> alumnos = new ArrayList<>();

    @OneToMany(mappedBy = "seccion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SeccionCursoHorario> cursosHorarios;
}


package edu.universidad.sistema.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Alumno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    private String apellido;

    @Email(message = "Debe ingresar un correo válido")
    private String correo;

    @Min(value = 16, message = "La edad mínima es 16")
    private int edad;

    private String carrera;

    @NotBlank(message = "El sexo es obligatorio")
    @Pattern(regexp = "H|M", message = "El sexo debe ser 'H' o 'M'")
    private String sexo; // Nuevo campo: "H" para hombre, "M" para mujer

    @ManyToOne
    @JoinColumn(name = "seccion_id")
    private Seccion seccion;

    @ManyToMany
    @JoinTable(
            name = "alumno_curso",
            joinColumns = @JoinColumn(name = "alumno_id"),
            inverseJoinColumns = @JoinColumn(name = "curso_id")
    )
    private List<Curso> cursos;

}







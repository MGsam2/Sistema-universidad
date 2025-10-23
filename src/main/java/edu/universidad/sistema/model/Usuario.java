package edu.universidad.sistema.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password;

    // rol: ADMIN, COORDINADOR, PROFESOR
    private String rol;

    // Relación opcional con la tabla Profesor
    @OneToOne
    @JoinColumn(name = "profesor_id")
    private Profesor profesor;
}


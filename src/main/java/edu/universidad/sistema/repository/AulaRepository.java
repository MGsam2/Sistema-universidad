package edu.universidad.sistema.repository;

import edu.universidad.sistema.model.Aula;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AulaRepository extends JpaRepository<Aula, Long> {
    List<Aula> findByDisponibleTrue(); // Solo aulas disponibles
}

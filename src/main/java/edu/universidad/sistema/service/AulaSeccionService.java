package edu.universidad.sistema.service;

import edu.universidad.sistema.model.Aula;
import edu.universidad.sistema.model.Seccion;
import edu.universidad.sistema.repository.AlumnoRepository;
import edu.universidad.sistema.repository.AulaRepository;
import edu.universidad.sistema.repository.SeccionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AulaSeccionService {

    private final SeccionRepository seccionRepo;
    private final AulaRepository aulaRepo;
    private final AlumnoRepository alumnoRepo;

    public List<Seccion> listarSecciones() {
        List<Seccion> secciones = seccionRepo.findAll();

        for (Seccion s : secciones) {
            int total = alumnoRepo.countBySeccion(s);
            int hombres = alumnoRepo.countBySeccionAndSexo(s, "H");
            int mujeres = alumnoRepo.countBySeccionAndSexo(s, "M");

            s.setCantidadAlumnos(total);
            s.setCantidadHombres(hombres);
            s.setCantidadMujeres(mujeres);
        }

        return secciones;
    }


    public void asignarAulasAutomaticamente() {
        List<Seccion> secciones = seccionRepo.findAll();
        List<Aula> aulasDisponibles = aulaRepo.findByDisponibleTrue();

        int index = 0;
        for (Seccion s : secciones) {
            // Si no hay aula asignada a la sección
            if (s.getAula() == null) {
                Aula aula;

                // Si hay aulas disponibles, tomar una
                if (index < aulasDisponibles.size()) {
                    aula = aulasDisponibles.get(index++);
                } else {
                    // Crear nueva aula automáticamente
                    aula = new Aula();
                    aula.setCodigo("Aula-" + (index + 1));
                    aula.setCapacidad(25); // Puedes ajustar capacidad por defecto
                    aula.setDisponible(true);
                    aula = aulaRepo.save(aula);
                    index++;
                }

                // Asignar aula a la sección
                s.setAula(aula);
                aula.setDisponible(false);
                aulaRepo.save(aula);
                seccionRepo.save(s);
            }
        }
    }
}


package edu.universidad.sistema.service;

import edu.universidad.sistema.model.Alumno;
import edu.universidad.sistema.model.Curso;
import edu.universidad.sistema.model.Seccion;
import edu.universidad.sistema.repository.AlumnoRepository;
import edu.universidad.sistema.repository.CursoRepository;
import edu.universidad.sistema.repository.SeccionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class BalanceoService {

    private final AlumnoRepository alumnoRepository;
    private final SeccionRepository seccionRepository;
    private final CursoRepository cursoRepository;

    public BalanceoService(AlumnoRepository alumnoRepository,
                           SeccionRepository seccionRepository,
                           CursoRepository cursoRepository) {
        this.alumnoRepository = alumnoRepository;
        this.seccionRepository = seccionRepository;
        this.cursoRepository = cursoRepository;
    }

    // Clase auxiliar interna (sin errores)
    private static class Counts {
        int hombres;
        int mujeres;

        Counts(int hombres, int mujeres) {
            this.hombres = hombres;
            this.mujeres = mujeres;
        }

        int total() {
            return hombres + mujeres;
        }
    }

    @Transactional
    public void balancearAlumnos() {
        List<Alumno> alumnos = alumnoRepository.findAll();
        if (alumnos.isEmpty()) return;

        // Limpiar relaciones antiguas
        alumnos.forEach(a -> a.setSeccion(null));
        alumnoRepository.flush();
        seccionRepository.deleteAll();

        // --- CONFIGURACIÓN BASE ---
        final int CAPACIDAD_MAX = 25;
        int totalAlumnos = alumnos.size();
        int numSecciones = (int) Math.ceil((double) totalAlumnos / CAPACIDAD_MAX);

        // Crear secciones nuevas
        List<Seccion> secciones = new ArrayList<>();
        for (int i = 0; i < numSecciones; i++) {
            Seccion s = new Seccion();
            s.setNombre(String.valueOf((char) ('A' + i)));
            seccionRepository.save(s);
            secciones.add(s);
        }

        // Separar alumnos por sexo
        List<Alumno> hombres = new ArrayList<>();
        List<Alumno> mujeres = new ArrayList<>();
        for (Alumno a : alumnos) {
            if ("H".equalsIgnoreCase(a.getSexo())) hombres.add(a);
            else mujeres.add(a);
        }

        int totalH = hombres.size();
        int totalM = mujeres.size();
        double ratioH = (double) totalH / totalAlumnos;
        double ratioM = (double) totalM / totalAlumnos;
        double tolerancia = 0.05; // 5%

        // --- ALGORITMO DE BALANCEO EQUILIBRADO ---
        // 1. Inicializamos la estructura para asignar conteos provisionales
        Map<Long, Counts> asignacionPorSeccion = new LinkedHashMap<>();
        for (Seccion s : secciones) {
            asignacionPorSeccion.put(s.getId(), new Counts(0, 0));
        }

        // 2. Distribución inicial proporcional con tolerancia
        for (Seccion s : secciones) {
            int capacidad = CAPACIDAD_MAX;
            int idealH = (int) Math.round(capacidad * ratioH);
            int idealM = capacidad - idealH;

            // Tolerancia
            int minH = Math.max(0, (int) Math.round(idealH * (1 - tolerancia)));
            int maxH = Math.min(capacidad, (int) Math.round(idealH * (1 + tolerancia)));

            // Ajuste por disponibilidad
            int asignarH = Math.min(totalH, idealH);
            if (asignarH < minH) asignarH = Math.min(totalH, minH);
            if (asignarH > maxH) asignarH = Math.min(totalH, maxH);

            int asignarM = capacidad - asignarH;
            if (asignarM > totalM) {
                asignarM = totalM;
                asignarH = Math.min(capacidad - asignarM, totalH);
            }

            asignacionPorSeccion.put(s.getId(), new Counts(asignarH, asignarM));
            totalH -= asignarH;
            totalM -= asignarM;
        }

        // 3. Si aún sobran alumnos, distribuirlos en secciones con espacio
        while (totalH > 0 || totalM > 0) {
            for (Seccion s : secciones) {
                Counts c = asignacionPorSeccion.get(s.getId());
                if (c.total() < CAPACIDAD_MAX) {
                    if (totalH > 0 && (c.hombres < c.mujeres || totalM == 0)) {
                        c.hombres++;
                        totalH--;
                    } else if (totalM > 0) {
                        c.mujeres++;
                        totalM--;
                    }
                }
                if (totalH <= 0 && totalM <= 0) break;
            }
        }

        // --- ASIGNACIÓN REAL ---
        Iterator<Alumno> itH = hombres.iterator();
        Iterator<Alumno> itM = mujeres.iterator();

        for (Seccion s : secciones) {
            Counts c = asignacionPorSeccion.get(s.getId());

            for (int i = 0; i < c.hombres && itH.hasNext(); i++) {
                Alumno a = itH.next();
                a.setSeccion(s);
                alumnoRepository.save(a);
            }
            for (int i = 0; i < c.mujeres && itM.hasNext(); i++) {
                Alumno a = itM.next();
                a.setSeccion(s);
                alumnoRepository.save(a);
            }
        }

        // --- SEGURIDAD: Asignar si algo quedó fuera ---
        List<Alumno> sinSeccion = alumnoRepository.findAll().stream()
                .filter(a -> a.getSeccion() == null)
                .toList();
        for (Alumno a : sinSeccion) {
            for (Seccion s : secciones) {
                long count = alumnoRepository.findAll().stream()
                        .filter(x -> x.getSeccion() != null && x.getSeccion().getId().equals(s.getId()))
                        .count();
                if (count < CAPACIDAD_MAX) {
                    a.setSeccion(s);
                    alumnoRepository.save(a);
                    break;
                }
            }
        }

        // --- ASIGNACIÓN DE CURSOS ---
        asignarCursosAAlumnos();
    }

    @Transactional
    public void asignarCursosAAlumnos() {
        List<Alumno> alumnos = alumnoRepository.findAll();
        List<Curso> cursos = cursoRepository.findAll();

        for (Alumno a : alumnos) {
            a.setCursos(new ArrayList<>(cursos));
            alumnoRepository.save(a);
        }
    }
}





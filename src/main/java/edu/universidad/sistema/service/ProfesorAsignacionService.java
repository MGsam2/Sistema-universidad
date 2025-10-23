package edu.universidad.sistema.service;

import edu.universidad.sistema.model.*;
import edu.universidad.sistema.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ProfesorAsignacionService {

    private final ProfesorRepository profesorRepository;
    private final CursoRepository cursoRepository;
    private final SeccionRepository seccionRepository;
    private final HorarioRepository horarioRepository;
    private final SeccionCursoHorarioRepository seccionCursoHorarioRepository;

    /*@Transactional
    public String asignarProfesoresAutomaticamente() {
        List<Profesor> profesores = profesorRepository.findAll();
        List<Curso> cursos = cursoRepository.findAll();
        List<Seccion> secciones = seccionRepository.findAll();
        List<Horario> horarios = horarioRepository.findAll();

        if (profesores.isEmpty() || cursos.isEmpty() || secciones.isEmpty() || horarios.isEmpty()) {
            return "⚠️ Faltan datos (profesores, cursos, secciones u horarios). No se pudo asignar.";
        }

        // Limpiar asignaciones anteriores
        seccionCursoHorarioRepository.deleteAll();

        Map<Profesor, Integer> cargaPorProfesor = new HashMap<>();
        profesores.forEach(p -> cargaPorProfesor.put(p, 0));

        // 👇 Nuevo mapa para saber en qué secciones ya enseña cada profesor
        Map<Long, Set<Long>> seccionesPorProfesor = new HashMap<>();
        profesores.forEach(p -> seccionesPorProfesor.put(p.getId(), new HashSet<>()));

        List<String> advertencias = new ArrayList<>();

        // Iterar por cada sección y curso
        for (Seccion seccion : secciones) {
            for (Curso curso : cursos) {

                // Filtrar profesores con especialidad que coincida
                List<Profesor> profesoresCompatibles = profesores.stream()
                        .filter(p -> p.getEspecialidad().equalsIgnoreCase(curso.getEspecialidadRequerida()))
                        .filter(p -> cargaPorProfesor.get(p) < 4) // no superar máximo
                        // 👇 Nueva regla: que aún no haya sido asignado a esta sección
                        .filter(p -> !seccionesPorProfesor.get(p.getId()).contains(seccion.getId()))
                        .toList();

                if (profesoresCompatibles.isEmpty()) {
                    advertencias.add("❌ No hay profesor disponible para el curso '" + curso.getNombre() +
                            "' en la sección " + seccion.getNombre());
                    continue;
                }

                Profesor profesorSeleccionado = null;
                Horario horarioSeleccionado = null;

                for (Profesor prof : profesoresCompatibles) {
                    Set<Long> horariosOcupados = obtenerHorariosOcupadosPorProfesor(prof);

                    // Buscar un horario que el profesor no tenga ocupado
                    Optional<Horario> horarioLibre = horarios.stream()
                            .filter(h -> !horariosOcupados.contains(h.getId()))
                            .findAny();

                    if (horarioLibre.isPresent()) {
                        profesorSeleccionado = prof;
                        horarioSeleccionado = horarioLibre.get();
                        break;
                    }
                }

                if (profesorSeleccionado == null || horarioSeleccionado == null) {
                    advertencias.add("⚠️ No se encontró horario disponible para curso '" + curso.getNombre() +
                            "' en la sección " + seccion.getNombre());
                    continue;
                }

                // Crear registro
                SeccionCursoHorario asignacion = new SeccionCursoHorario();
                asignacion.setSeccion(seccion);
                asignacion.setCurso(curso);
                asignacion.setProfesor(profesorSeleccionado);
                asignacion.setHorario(horarioSeleccionado);
                seccionCursoHorarioRepository.save(asignacion);

                // Actualizar carga y secciones en las que enseña
                cargaPorProfesor.put(profesorSeleccionado, cargaPorProfesor.get(profesorSeleccionado) + 1);
                seccionesPorProfesor.get(profesorSeleccionado.getId()).add(seccion.getId());
            }
        }

        // Verificar profesores con carga menor a 2 cursos
        for (Profesor prof : profesores) {
            if (cargaPorProfesor.get(prof) < 2) {
                advertencias.add("⚠️ El profesor " + prof.getNombre() + " tiene carga baja (" +
                        cargaPorProfesor.get(prof) + " cursos).");
            }
        }

        // Resultado final
        if (advertencias.isEmpty()) {
            return "✅ Profesores asignados correctamente a todos los cursos y secciones.";
        } else {
            return "⚠️ Asignación completada con advertencias:\n" + String.join("\n", advertencias);
        }
    }*/

    /*@Transactional
    public String asignarProfesoresAutomaticamente() {
        List<Profesor> profesores = profesorRepository.findAll();
        List<Curso> cursos = cursoRepository.findAll();
        List<Seccion> secciones = seccionRepository.findAll();
        List<Horario> horarios = horarioRepository.findAll();

        if (profesores.isEmpty() || cursos.isEmpty() || secciones.isEmpty() || horarios.isEmpty()) {
            return "⚠️ Faltan datos (profesores, cursos, secciones u horarios). No se pudo asignar.";
        }

        // ⚠️ Ya NO eliminamos todas las asignaciones
        List<SeccionCursoHorario> asignaciones = seccionCursoHorarioRepository.findAll();

        Map<Profesor, Integer> cargaPorProfesor = new HashMap<>();
        profesores.forEach(p -> cargaPorProfesor.put(p, 0));

        // 👇 Nuevo mapa para saber en qué secciones ya enseña cada profesor
        Map<Long, Set<Long>> seccionesPorProfesor = new HashMap<>();
        profesores.forEach(p -> seccionesPorProfesor.put(p.getId(), new HashSet<>()));

        List<String> advertencias = new ArrayList<>();

        // Iterar por cada registro de SeccionCursoHorario existente (ya con horarios)
        for (SeccionCursoHorario asignacion : asignaciones) {
            Seccion seccion = asignacion.getSeccion();
            Curso curso = asignacion.getCurso();

            // Filtrar profesores con especialidad que coincida
            List<Profesor> profesoresCompatibles = profesores.stream()
                    .filter(p -> p.getEspecialidad().equalsIgnoreCase(curso.getEspecialidadRequerida()))
                    .filter(p -> cargaPorProfesor.get(p) < 4)
                    .filter(p -> !seccionesPorProfesor.get(p.getId()).contains(seccion.getId()))
                    .toList();

            if (profesoresCompatibles.isEmpty()) {
                advertencias.add("❌ No hay profesor disponible para el curso '" + curso.getNombre() +
                        "' en la sección " + seccion.getNombre());
                continue;
            }

            Profesor profesorSeleccionado = null;
            Horario horarioSeleccionado = asignacion.getHorario(); // ✅ Mantiene el horario original

            for (Profesor prof : profesoresCompatibles) {
                Set<Long> horariosOcupados = obtenerHorariosOcupadosPorProfesor(prof);

                // Verificar que el horario actual no esté ocupado por este profesor
                if (!horariosOcupados.contains(horarioSeleccionado.getId())) {
                    profesorSeleccionado = prof;
                    break;
                }
            }

            if (profesorSeleccionado == null) {
                advertencias.add("⚠️ No se encontró profesor disponible para el curso '" + curso.getNombre() +
                        "' en la sección " + seccion.getNombre() + " en el horario " + horarioSeleccionado.getRango());
                continue;
            }

            // ✅ Actualizar el profesor, conservar horario
            asignacion.setProfesor(profesorSeleccionado);
            seccionCursoHorarioRepository.save(asignacion);

            cargaPorProfesor.put(profesorSeleccionado, cargaPorProfesor.get(profesorSeleccionado) + 1);
            seccionesPorProfesor.get(profesorSeleccionado.getId()).add(seccion.getId());
        }

        // Verificar profesores con carga baja
        for (Profesor prof : profesores) {
            if (cargaPorProfesor.get(prof) < 2) {
                advertencias.add("⚠️ El profesor " + prof.getNombre() + " tiene carga baja (" +
                        cargaPorProfesor.get(prof) + " cursos).");
            }
        }

        // Resultado final
        if (advertencias.isEmpty()) {
            return "✅ Profesores asignados correctamente a todos los cursos y secciones (horarios conservados).";
        } else {
            return "⚠️ Asignación completada con advertencias:\n" + String.join("\n", advertencias);
        }
    }*/

    @Transactional
    public String asignarProfesoresAutomaticamente() {
        List<Profesor> profesores = profesorRepository.findAll();
        List<SeccionCursoHorario> asignacionesSinProfesor = seccionCursoHorarioRepository.findByProfesorIsNull();

        if (profesores.isEmpty() || asignacionesSinProfesor.isEmpty()) {
            return "⚠️ No hay profesores o no hay asignaciones sin profesor. No se pudo asignar.";
        }

        // Inicializar mapas para carga y secciones por profesor
        Map<Profesor, Integer> cargaPorProfesor = new HashMap<>();
        Map<Long, Set<Long>> seccionesPorProfesor = new HashMap<>();
        profesores.forEach(p -> {
            cargaPorProfesor.put(p, 0);
            seccionesPorProfesor.put(p.getId(), new HashSet<>());
        });

        // Contabilizar carga y secciones de asignaciones existentes
        List<SeccionCursoHorario> asignacionesExistentes = seccionCursoHorarioRepository.findAll();
        for (SeccionCursoHorario asign : asignacionesExistentes) {
            Profesor prof = asign.getProfesor();
            if (prof != null) {
                cargaPorProfesor.put(prof, cargaPorProfesor.get(prof) + 1);
                seccionesPorProfesor.get(prof.getId()).add(asign.getSeccion().getId());
            }
        }

        List<String> advertencias = new ArrayList<>();

        // Iterar sobre asignaciones sin profesor
        for (SeccionCursoHorario asign : asignacionesSinProfesor) {
            Seccion seccion = asign.getSeccion();
            Curso curso = asign.getCurso();

            // Filtrar profesores compatibles
            List<Profesor> profesoresCompatibles = profesores.stream()
                    .filter(p -> p.getEspecialidad().equalsIgnoreCase(curso.getEspecialidadRequerida()))
                    .filter(p -> cargaPorProfesor.get(p) < 4)
                    .filter(p -> !seccionesPorProfesor.get(p.getId()).contains(seccion.getId()))
                    .toList();

            if (profesoresCompatibles.isEmpty()) {
                advertencias.add("❌ No hay profesor disponible para el curso '" + curso.getNombre() +
                        "' en la sección " + seccion.getNombre());
                continue;
            }

            Profesor profesorSeleccionado = null;

            for (Profesor prof : profesoresCompatibles) {
                Set<Long> horariosOcupados = obtenerHorariosOcupadosPorProfesor(prof);
                // Validar que no tenga asignación en el horario de esta sección-curso
                if (!horariosOcupados.contains(asign.getHorario().getId())) {
                    profesorSeleccionado = prof;
                    break;
                }
            }

            if (profesorSeleccionado == null) {
                advertencias.add("⚠️ No se encontró profesor disponible para el curso '" + curso.getNombre() +
                        "' en la sección " + seccion.getNombre());
                continue;
            }

            // Asignar profesor
            asign.setProfesor(profesorSeleccionado);
            seccionCursoHorarioRepository.save(asign);

            // Actualizar carga y secciones del profesor
            cargaPorProfesor.put(profesorSeleccionado, cargaPorProfesor.get(profesorSeleccionado) + 1);
            seccionesPorProfesor.get(profesorSeleccionado.getId()).add(seccion.getId());
        }

        // Verificar carga mínima por profesor
        for (Profesor prof : profesores) {
            if (cargaPorProfesor.get(prof) < 2) {
                advertencias.add("⚠️ El profesor " + prof.getNombre() + " tiene carga baja (" +
                        cargaPorProfesor.get(prof) + " cursos).");
            }
        }

        if (advertencias.isEmpty()) {
            return "✅ Profesores asignados correctamente a los cursos sin profesor.";
        } else {
            return "⚠️ Asignación completada con advertencias:\n" + String.join("\n", advertencias);
        }
    }




    // Obtener los horarios ya asignados a un profesor
    private Set<Long> obtenerHorariosOcupadosPorProfesor(Profesor profesor) {
        List<SeccionCursoHorario> asignaciones = seccionCursoHorarioRepository.findByProfesor(profesor);
        Set<Long> ids = new HashSet<>();
        for (SeccionCursoHorario sch : asignaciones) {
            if (sch.getHorario() != null) {
                ids.add(sch.getHorario().getId());
            }
        }
        return ids;
    }

    public List<SeccionCursoHorario> obtenerAsignaciones() {
        return seccionCursoHorarioRepository.findAll();
    }

}


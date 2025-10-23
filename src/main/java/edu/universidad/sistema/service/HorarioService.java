package edu.universidad.sistema.service;

import edu.universidad.sistema.model.*;
import edu.universidad.sistema.repository.HorarioRepository;
import edu.universidad.sistema.repository.SeccionCursoHorarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class HorarioService {

    private final HorarioRepository horarioRepository;
    private final SeccionCursoHorarioRepository seccionCursoHorarioRepository;

    public HorarioService(HorarioRepository horarioRepository,
                          SeccionCursoHorarioRepository seccionCursoHorarioRepository) {
        this.horarioRepository = horarioRepository;
        this.seccionCursoHorarioRepository = seccionCursoHorarioRepository;
    }

    /*@Transactional
    public void asignarHorarios1(List<Seccion> secciones, List<Curso> cursos) {
        List<Horario> horarios = horarioRepository.findAll();

        if (horarios.size() < cursos.size()) {
            throw new RuntimeException("No hay suficientes horarios para los cursos");
        }

        // Limpiar asignaciones previas
        seccionCursoHorarioRepository.deleteAll();

        for (Seccion s : secciones) {
            for (int i = 0; i < cursos.size(); i++) {
                Curso c = cursos.get(i);
                Horario h = horarios.get(i); // asigna horario rotativo 1:1 curso
                SeccionCursoHorario sch = new SeccionCursoHorario();
                sch.setSeccion(s);
                sch.setCurso(c);
                sch.setHorario(h);
                seccionCursoHorarioRepository.save(sch);
            }
        }
    }*/

    /*@Transactional
    public void asignarHorarios2(List<Seccion> secciones, List<Curso> cursos) {
        List<Horario> horarios = horarioRepository.findAll();

        if (horarios.isEmpty()) {
            throw new RuntimeException("No hay horarios disponibles en la base de datos");
        }

        // Limpiar asignaciones previas
        seccionCursoHorarioRepository.deleteAll();

        Random random = new Random();

        for (Seccion seccion : secciones) {
            // Crear una copia mezclada de los horarios para cada sección
            List<Horario> horariosAleatorios = new ArrayList<>(horarios);
            Collections.shuffle(horariosAleatorios, random);

            int indexHorario = 0;

            for (Curso curso : cursos) {
                // Si se acaban los horarios, reiniciamos la lista mezclada
                if (indexHorario >= horariosAleatorios.size()) {
                    Collections.shuffle(horariosAleatorios, random);
                    indexHorario = 0;
                }

                Horario horarioAsignado = horariosAleatorios.get(indexHorario);

                SeccionCursoHorario sch = new SeccionCursoHorario();
                sch.setSeccion(seccion);
                sch.setCurso(curso);
                sch.setHorario(horarioAsignado);

                seccionCursoHorarioRepository.save(sch);
                indexHorario++;
            }
        }
    }*/

    /*@Transactional
    public String asignarHorarios(List<Seccion> secciones, List<Curso> cursos) {
        List<Horario> horarios = horarioRepository.findAll();

        if (horarios.isEmpty()) {
            return "⚠️ No hay horarios definidos.";
        }
        if (cursos.isEmpty() || secciones.isEmpty()) {
            return "⚠️ No hay cursos o no hay secciones.";
        }

        // Limpiar asignaciones previas (si ese es el comportamiento deseado)
        seccionCursoHorarioRepository.deleteAll();

        // Map para controlar qué horarios ya se usaron por curso (cursoId -> set horarioId)
        Map<Long, Set<Long>> horariosUsadosPorCurso = new HashMap<>();
        // Map para contar cuántas veces se ha usado cada horario globalmente (horarioId -> count)
        Map<Long, Integer> usoHorarioGlobal = new HashMap<>();
        for (Horario h : horarios) usoHorarioGlobal.put(h.getId(), 0);

        List<String> advertencias = new ArrayList<>();

        for (Seccion seccion : secciones) {
            // Set de horarios ya usados en ESTA sección (no queremos duplicados en la misma sección)
            Set<Long> horariosUsadosEnSeccion = new HashSet<>();

            for (Curso curso : cursos) {
                horariosUsadosPorCurso.putIfAbsent(curso.getId(), new HashSet<>());

                // Intentar encontrar un horario que:
                //  - no esté usado en esta sección
                //  - y que tampoco haya sido usado anteriormente para este curso (en otras secciones)
                Optional<Horario> horarioIdeal = horarios.stream()
                        .filter(h -> !horariosUsadosEnSeccion.contains(h.getId()))
                        .filter(h -> !horariosUsadosPorCurso.get(curso.getId()).contains(h.getId()))
                        .findFirst();

                Horario elegido = null;

                if (horarioIdeal.isPresent()) {
                    elegido = horarioIdeal.get();
                } else {
                    // Si no hay horario que cumpla la condición (p. ej. secciones > horarios),
                    // elegir el horario no usado en esta sección con menor uso global (balance)
                    Optional<Horario> fallback = horarios.stream()
                            .filter(h -> !horariosUsadosEnSeccion.contains(h.getId()))
                            .min(Comparator.comparingInt(h -> usoHorarioGlobal.getOrDefault(h.getId(), 0)));

                    if (fallback.isPresent()) {
                        elegido = fallback.get();
                        advertencias.add("⚠️ Para el curso '" + curso.getNombre()
                                + "' en la sección " + seccion.getNombre()
                                + " no se encontró horario completamente nuevo. Se asignó el horario menos usado: "
                                + elegido.getRango());
                    } else {
                        advertencias.add("❌ No hay horarios libres para asignar curso '" + curso.getNombre()
                                + "' en la sección " + seccion.getNombre());
                        continue;
                    }
                }

                // Crear y persistir la asignación
                SeccionCursoHorario sch = new SeccionCursoHorario();
                sch.setSeccion(seccion);
                sch.setCurso(curso);
                sch.setHorario(elegido);
                seccionCursoHorarioRepository.save(sch);

                // Actualizar estructuras de control
                horariosUsadosEnSeccion.add(elegido.getId());
                horariosUsadosPorCurso.get(curso.getId()).add(elegido.getId());
                usoHorarioGlobal.put(elegido.getId(), usoHorarioGlobal.getOrDefault(elegido.getId(), 0) + 1);
            }
        }

        // Mensaje de resultado
        if (advertencias.isEmpty()) {
            return "✅ Horarios asignados respetando la regla de evitar que el mismo curso coincida en horario entre secciones (en la medida de lo posible).";
        } else {
            return "⚠️ Asignación completada con advertencias:\n" + String.join("\n", advertencias);
        }
    }*/

    @Transactional
    public String asignarHorarios(List<Seccion> secciones, List<Curso> cursos) {
        List<Horario> horarios = horarioRepository.findAll();

        if (horarios.isEmpty()) {
            return "⚠️ No hay horarios definidos.";
        }
        if (cursos.isEmpty() || secciones.isEmpty()) {
            return "⚠️ No hay cursos o no hay secciones.";
        }

        seccionCursoHorarioRepository.deleteAll();

        List<String> advertencias = new ArrayList<>();
        int totalHorarios = horarios.size();

        // Control de uso por curso (para evitar repetir mismo horario entre secciones)
        Map<Long, Set<Long>> horariosUsadosPorCurso = new HashMap<>();

        // Para rotar horarios entre secciones (round-robin)
        int desplazamiento = 0;

        for (Seccion seccion : secciones) {
            // Desplazamiento rotatorio para esta sección
            int indexInicio = desplazamiento % totalHorarios;
            desplazamiento++;

            // Crear una lista rotada de horarios
            List<Horario> horariosRotados = new ArrayList<>();
            for (int i = 0; i < totalHorarios; i++) {
                horariosRotados.add(horarios.get((indexInicio + i) % totalHorarios));
            }

            // Set local de horarios usados en esta sección
            Set<Long> horariosUsadosEnSeccion = new HashSet<>();

            for (int i = 0; i < cursos.size(); i++) {
                Curso curso = cursos.get(i);
                horariosUsadosPorCurso.putIfAbsent(curso.getId(), new HashSet<>());

                Horario horarioElegido = null;

                // 1️⃣ Intentar asignar un horario de la lista rotada
                for (Horario h : horariosRotados) {
                    boolean libreEnSeccion = !horariosUsadosEnSeccion.contains(h.getId());
                    boolean libreEnCurso = !horariosUsadosPorCurso.get(curso.getId()).contains(h.getId());
                    if (libreEnSeccion && libreEnCurso) {
                        horarioElegido = h;
                        break;
                    }
                }

                // 2️⃣ Si no hay horario completamente libre, buscar el menos usado globalmente
                if (horarioElegido == null) {
                    for (Horario h : horariosRotados) {
                        if (!horariosUsadosEnSeccion.contains(h.getId())) {
                            horarioElegido = h;
                            advertencias.add("⚠️ Para el curso '" + curso.getNombre()
                                    + "' en la sección '" + seccion.getNombre()
                                    + "' se reutilizó horario: " + h.getRango());
                            break;
                        }
                    }
                }

                if (horarioElegido == null) {
                    advertencias.add("❌ No se pudo asignar horario para curso '" + curso.getNombre()
                            + "' en sección '" + seccion.getNombre() + "'.");
                    continue;
                }

                // Guardar asignación
                SeccionCursoHorario sch = new SeccionCursoHorario();
                sch.setSeccion(seccion);
                sch.setCurso(curso);
                sch.setHorario(horarioElegido);
                seccionCursoHorarioRepository.save(sch);

                // Actualizar estructuras de control
                horariosUsadosEnSeccion.add(horarioElegido.getId());
                horariosUsadosPorCurso.get(curso.getId()).add(horarioElegido.getId());
            }
        }

        // Resultado final
        if (advertencias.isEmpty()) {
            return "✅ Horarios asignados con rotación y sin coincidencias entre secciones.";
        } else {
            return "⚠️ Asignación completada con advertencias:\n" + String.join("\n", advertencias);
        }
    }



}


package edu.universidad.sistema.service;

import edu.universidad.sistema.model.Alumno;
import edu.universidad.sistema.repository.AlumnoRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

@Service
public class AlumnoCsvService {

    private final AlumnoRepository alumnoRepository;

    public AlumnoCsvService(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    public void cargarDesdeCsv(MultipartFile file) throws Exception {
        try (
                Reader readerOriginal = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))
        ) {
            // Eliminar BOM si existe
            BufferedReader reader = new BufferedReader(readerOriginal);
            reader.mark(1);
            if (reader.read() != '\ufeff') {
                reader.reset();
            }

            CSVParser csvParser = new CSVParser(reader,
                    CSVFormat.DEFAULT.withFirstRecordAsHeader().withTrim());

            for (CSVRecord record : csvParser) {
                Alumno alumno = new Alumno();
                alumno.setNombre(record.get("nombre"));
                alumno.setApellido(record.get("apellido"));
                alumno.setCorreo(record.get("correo"));
                alumno.setCarrera(record.get("carrera"));

                // Edad, si existe
                if (record.isMapped("edad") && !record.get("edad").isEmpty()) {
                    alumno.setEdad(Integer.parseInt(record.get("edad")));
                }

                // Sexo, obligatorio
                if (record.isMapped("sexo") && !record.get("sexo").isEmpty()) {
                    alumno.setSexo(record.get("sexo").toUpperCase());
                } else {
                    throw new Exception("La columna 'sexo' es obligatoria en el CSV");
                }

                alumnoRepository.save(alumno);
            }
        } catch (Exception e) {
            throw new Exception("Error al procesar el archivo CSV: " + e.getMessage());
        }
    }
}





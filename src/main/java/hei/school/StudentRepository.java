package hei.school;

import java.util.List;
import java.util.Map;

/**
 * Port (abstraction) pour l'accès aux étudiants.
 */
public interface StudentRepository {
    List<Map<String, Object>> findAll();

    List<Map<String, Object>> findTranscriptRows(long studentId);

    Map<String, Object> findStudentById(long studentId);
}

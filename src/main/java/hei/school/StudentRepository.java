package hei.school;

import java.util.List;
import java.util.Optional;

/**
 * Port (abstraction) pour l'accès aux étudiants.
 */
public interface StudentRepository {
    List<StudentRow> findAll();

    List<TranscriptRow> findTranscriptRows(long studentId);

    Optional<StudentRow> findStudentById(long studentId);
}

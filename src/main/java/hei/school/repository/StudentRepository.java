package hei.school.repository;

import java.util.List;
import java.util.Optional;

import hei.school.model.StudentRow;
import hei.school.model.TranscriptRow;

/**
 * Port (abstraction) pour l'accès aux étudiants.
 */
public interface StudentRepository {
    List<StudentRow> findAll();

    List<TranscriptRow> findTranscriptRows(long studentId);

    Optional<StudentRow> findStudentById(long studentId);
}

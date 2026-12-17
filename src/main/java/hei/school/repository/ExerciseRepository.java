package hei.school.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import hei.school.model.Exercise;
import hei.school.model.ExerciseRow;
import hei.school.model.ExerciseStart;

/**
 * Port (abstraction) pour l'accès aux exercices et aux démarrages d'exercices.
 */
public interface ExerciseRepository {
    List<Exercise> findAll();

    Optional<Exercise> findById(long id);

    Optional<ExerciseRow> findRowById(long id);

    boolean studentExists(long studentId);

    Optional<ExerciseStart> findStart(long exerciseId, long studentId);

    void insertStart(long exerciseId, long studentId, LocalDateTime startedAt);

    void insertExercise(long teacherId, String title, String description, double maxPoints,
                        java.sql.Date deadline, Integer durationMinutes);

    Long findMaxExerciseId();
}

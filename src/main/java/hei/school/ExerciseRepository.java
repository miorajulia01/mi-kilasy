package hei.school;

import java.util.List;
import java.util.Map;

/**
 * Port (abstraction) pour l'accès aux exercices et aux démarrages d'exercices.
 */
public interface ExerciseRepository {
    List<Exercise> findAll();

    Exercise findById(long id);

    List<Map<String, Object>> findRowsById(long id);

    boolean studentExists(long studentId);

    List<Map<String, Object>> findStart(long exerciseId, long studentId);

    void insertStart(long exerciseId, long studentId, java.sql.Timestamp startedAt);

    void insertExercise(long teacherId, String title, Object description, double maxPoints,
                        Object deadline, Integer durationMinutes);

    Long findMaxExerciseId();
}

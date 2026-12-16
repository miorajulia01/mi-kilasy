package hei.school;

import java.util.List;
import java.util.Map;

/**
 * Port (abstraction) pour l'accès aux soumissions.
 */
public interface SubmissionRepository {
    int countByExerciseAndStudent(long exerciseId, long studentId);

    void insertSubmission(long exerciseId, long studentId, String content, String repoUrl, java.sql.Timestamp submittedAt);

    Long findMaxSubmissionId();

    List<Map<String, Object>> findSubmissionWithExercise(long submissionId);

    List<Map<String, Object>> findSubmissionForGrading(long submissionId);

    void updateGrade(long submissionId, double points, String feedback);
}

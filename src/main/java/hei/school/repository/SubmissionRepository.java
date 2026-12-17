package hei.school.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import hei.school.model.SubmissionForGrading;
import hei.school.model.SubmissionView;

/**
 * Port (abstraction) pour l'accès aux soumissions.
 */
public interface SubmissionRepository {
    int countByExerciseAndStudent(long exerciseId, long studentId);

    void insertSubmission(long exerciseId, long studentId, String content, String repoUrl, LocalDateTime submittedAt);

    Long findMaxSubmissionId();

    Optional<SubmissionView> findSubmissionWithExercise(long submissionId);

    Optional<SubmissionForGrading> findSubmissionForGrading(long submissionId);

    void updateGrade(long submissionId, double points, String feedback);
}

package hei.school.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import hei.school.dto.GradeResponse;
import hei.school.dto.SubmitResponse;
import hei.school.model.ExerciseRow;
import hei.school.model.ExerciseStart;
import hei.school.model.SubmissionForGrading;
import hei.school.model.SubmissionView;
import hei.school.notifier.GradeNotification;
import hei.school.notifier.GradeNotifier;
import hei.school.repository.ExerciseRepository;
import hei.school.repository.StudentRepository;
import hei.school.repository.SubmissionRepository;

@Service
public class SubmissionService {

    private final ExerciseRepository exerciseRepository;
    private final StudentRepository studentRepository;
    private final SubmissionRepository submissionRepository;
    private final List<GradeNotifier> gradeNotifiers;

    public SubmissionService(ExerciseRepository exerciseRepository,
                             StudentRepository studentRepository,
                             SubmissionRepository submissionRepository,
                             List<GradeNotifier> gradeNotifiers) {
        this.exerciseRepository = exerciseRepository;
        this.studentRepository = studentRepository;
        this.submissionRepository = submissionRepository;
        this.gradeNotifiers = gradeNotifiers;
    }

    public static class SubmitResult {
        public final boolean ok;
        public final String error;
        public final int statusCode;
        public final Object body;

        private SubmitResult(boolean ok, String error, int statusCode, Object body) {
            this.ok = ok;
            this.error = error;
            this.statusCode = statusCode;
            this.body = body;
        }

        public static SubmitResult error(int statusCode, String error) {
            return new SubmitResult(false, error, statusCode, null);
        }

        public static SubmitResult ok(int statusCode, Object body) {
            return new SubmitResult(true, null, statusCode, body);
        }
    }

    public SubmitResult submit(long exerciseId, Map<String, Object> request) {
        if (request.get("studentId") == null) {
            return SubmitResult.error(400, "studentId est obligatoire");
        }
        long studentId = ((Number) request.get("studentId")).longValue();
        String content = (String) request.get("content");
        String repoUrl = (String) request.get("repoUrl");
        if ((content == null || content.isBlank()) && (repoUrl == null || repoUrl.isBlank())) {
            return SubmitResult.error(400, "Il faut du code ou un lien vers un dépôt GitHub");
        }
        if (repoUrl != null && !repoUrl.isBlank() && !repoUrl.startsWith("https://github.com/")) {
            return SubmitResult.error(400, "Le lien doit pointer vers GitHub");
        }

        ExerciseRow exercise = exerciseRepository.findRowById(exerciseId).orElse(null);
        if (exercise == null) {
            return SubmitResult.error(404, "Exercice introuvable");
        }
        if (studentRepository.findStudentById(studentId).isEmpty()) {
            return SubmitResult.error(404, "Étudiant introuvable");
        }
        if (submissionRepository.countByExerciseAndStudent(exerciseId, studentId) > 0) {
            return SubmitResult.error(409, "Cet étudiant a déjà soumis cet exercice");
        }

        LocalDate deadline = exercise.deadline();
        Integer duration = exercise.durationMinutes();
        LocalDateTime now = LocalDateTime.now();
        if (duration != null) {
            ExerciseStart start = exerciseRepository.findStart(exerciseId, studentId).orElse(null);
            if (start == null) {
                return SubmitResult.error(422,
                        "Cet exercice est minuté : démarrez-le avec POST /exercises/" + exerciseId + "/start avant de soumettre");
            }
            LocalDateTime startedAt = start.startedAt();
            if (now.isAfter(startedAt.plusMinutes(duration))) {
                return SubmitResult.error(422,
                        "Temps écoulé : l'exercice durait " + duration + " minutes et a été démarré à " + startedAt);
            }
        }
        boolean late = deadline != null && now.toLocalDate().isAfter(deadline);

        submissionRepository.insertSubmission(exerciseId, studentId, content, repoUrl, now);
        Long submissionId = submissionRepository.findMaxSubmissionId();

        SubmitResponse response = new SubmitResponse(
                submissionId, now, late, late ? "Soumission enregistrée, mais en retard" : "Soumission enregistrée");
        return SubmitResult.ok(201, response);
    }

    public SubmissionView getSubmissionOrNull(long submissionId) {
        return submissionRepository.findSubmissionWithExercise(submissionId).orElse(null);
    }

    public static class GradeResult {
        public final boolean ok;
        public final String error;
        public final int statusCode;
        public final Object body;

        private GradeResult(boolean ok, String error, int statusCode, Object body) {
            this.ok = ok;
            this.error = error;
            this.statusCode = statusCode;
            this.body = body;
        }

        public static GradeResult error(int statusCode, String error) {
            return new GradeResult(false, error, statusCode, null);
        }

        public static GradeResult ok(Object body) {
            return new GradeResult(true, null, 200, body);
        }
    }

    public GradeResult gradeSubmission(long submissionId, Map<String, Object> request) {
        if (request.get("points") == null) {
            return GradeResult.error(400, "points est obligatoire");
        }
        double points = ((Number) request.get("points")).doubleValue();
        String feedback = (String) request.get("feedback");

        SubmissionForGrading submission = submissionRepository.findSubmissionForGrading(submissionId).orElse(null);
        if (submission == null) {
            return GradeResult.error(404, "Soumission introuvable");
        }
        double max = submission.maxPoints().doubleValue();
        if (points < 0 || points > max) {
            return GradeResult.error(400, "Les points doivent être entre 0 et " + max);
        }

        submissionRepository.updateGrade(submissionId, points, feedback);

        LocalDate deadline = submission.deadline();
        LocalDateTime submittedAt = submission.submittedAt();
        boolean late = deadline != null && submittedAt.toLocalDate().isAfter(deadline);

        long daysLate = GradingPolicy.computeDaysLate(deadline, submittedAt);
        double grade = GradingPolicy.computeGradeForSubmissionController(points, max, daysLate);

        String firstName = submission.fullName().split(" ")[0];
        GradeNotification notification = new GradeNotification(
                firstName, submission.exerciseTitle(), grade, feedback, submission.email(), submission.phone());
        for (GradeNotifier notifier : gradeNotifiers) {
            notifier.send(notification);
        }

        GradeResponse response = new GradeResponse(submissionId, points, max, grade, late, feedback);
        return GradeResult.ok(response);
    }
}

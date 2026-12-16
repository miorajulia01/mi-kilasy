package hei.school;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class SubmissionService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private JavaMailSender mailSender;

    public static class SubmitResult {
        public final boolean ok;
        public final String error;
        public final int statusCode;
        public final Map<String, Object> body;

        private SubmitResult(boolean ok, String error, int statusCode, Map<String, Object> body) {
            this.ok = ok;
            this.error = error;
            this.statusCode = statusCode;
            this.body = body;
        }

        public static SubmitResult error(int statusCode, String error) {
            return new SubmitResult(false, error, statusCode, null);
        }

        public static SubmitResult ok(int statusCode, Map<String, Object> body) {
            return new SubmitResult(true, null, statusCode, body);
        }
    }

    public SubmitResult submit(long exerciseId, Map<String, Object> body) {
        if (body.get("studentId") == null) {
            return SubmitResult.error(400, "studentId est obligatoire");
        }
        long studentId = ((Number) body.get("studentId")).longValue();
        String content = (String) body.get("content");
        String repoUrl = (String) body.get("repoUrl");
        if ((content == null || content.isBlank()) && (repoUrl == null || repoUrl.isBlank())) {
            return SubmitResult.error(400, "Il faut du code ou un lien vers un dépôt GitHub");
        }
        if (repoUrl != null && !repoUrl.isBlank() && !repoUrl.startsWith("https://github.com/")) {
            return SubmitResult.error(400, "Le lien doit pointer vers GitHub");
        }

        List<Map<String, Object>> exercises = jdbcTemplate.queryForList("SELECT * FROM exercise WHERE id = ?", exerciseId);
        if (exercises.isEmpty()) {
            return SubmitResult.error(404, "Exercice introuvable");
        }
        List<Map<String, Object>> students = jdbcTemplate.queryForList("SELECT * FROM student WHERE id = ?", studentId);
        if (students.isEmpty()) {
            return SubmitResult.error(404, "Étudiant introuvable");
        }
        Integer already = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM submission WHERE exercise_id = ? AND student_id = ?", Integer.class, exerciseId, studentId);
        if (already != null && already > 0) {
            return SubmitResult.error(409, "Cet étudiant a déjà soumis cet exercice");
        }

        LocalDate deadline = exercises.get(0).get("deadline") == null ? null
                : ((java.sql.Date) exercises.get(0).get("deadline")).toLocalDate();
        Integer duration = (Integer) exercises.get(0).get("duration_minutes");
        LocalDateTime now = LocalDateTime.now();
        if (duration != null) {
            List<Map<String, Object>> starts = jdbcTemplate.queryForList(
                    "SELECT started_at FROM exercise_start WHERE exercise_id = ? AND student_id = ?", exerciseId, studentId);
            if (starts.isEmpty()) {
                return SubmitResult.error(422,
                        "Cet exercice est minuté : démarrez-le avec POST /exercises/" + exerciseId + "/start avant de soumettre");
            }
            LocalDateTime startedAt = ((Timestamp) starts.get(0).get("started_at")).toLocalDateTime();
            if (now.isAfter(startedAt.plusMinutes(duration))) {
                return SubmitResult.error(422,
                        "Temps écoulé : l'exercice durait " + duration + " minutes et a été démarré à " + startedAt);
            }
        }
        boolean late = deadline != null && now.toLocalDate().isAfter(deadline);

        jdbcTemplate.update(
                "INSERT INTO submission (exercise_id, student_id, content, repo_url, submitted_at) VALUES (?, ?, ?, ?, ?)",
                exerciseId, studentId, content, repoUrl, Timestamp.valueOf(now));
        Long submissionId = jdbcTemplate.queryForObject("SELECT max(id) FROM submission", Long.class);

        Map<String, Object> result = new HashMap<>();
        result.put("id", submissionId);
        result.put("submittedAt", now);
        result.put("late", late);
        result.put("message", late ? "Soumission enregistrée, mais en retard" : "Soumission enregistrée");
        return SubmitResult.ok(201, result);
    }

    public Map<String, Object> getSubmissionOrNull(long submissionId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT s.*, e.title, e.deadline, e.max_points FROM submission s JOIN exercise e ON e.id = s.exercise_id WHERE s.id = ?",
                submissionId);
        if (rows.isEmpty()) {
            return null;
        }
        Map<String, Object> row = rows.get(0);
        LocalDate deadline = row.get("deadline") == null ? null : ((java.sql.Date) row.get("deadline")).toLocalDate();
        LocalDateTime submittedAt = ((Timestamp) row.get("submitted_at")).toLocalDateTime();

        Map<String, Object> result = new HashMap<>();
        result.put("id", row.get("id"));
        result.put("exercise", row.get("title"));
        result.put("studentId", row.get("student_id"));
        result.put("content", row.get("content"));
        result.put("repoUrl", row.get("repo_url"));
        result.put("submittedAt", submittedAt);
        result.put("late", deadline != null && submittedAt.toLocalDate().isAfter(deadline));
        if (row.get("raw_points") != null) {
            double raw = ((BigDecimal) row.get("raw_points")).doubleValue();
            double max = ((BigDecimal) row.get("max_points")).doubleValue();
            result.put("rawPoints", raw);
            long daysLate = GradingPolicy.computeDaysLate(deadline, submittedAt);
            result.put("grade", GradingPolicy.computeGradeForSubmissionController(raw, max, daysLate));
            result.put("feedback", row.get("feedback"));
        }
        return result;
    }

    public static class GradeResult {
        public final boolean ok;
        public final String error;
        public final int statusCode;
        public final Map<String, Object> body;

        private GradeResult(boolean ok, String error, int statusCode, Map<String, Object> body) {
            this.ok = ok;
            this.error = error;
            this.statusCode = statusCode;
            this.body = body;
        }

        public static GradeResult error(int statusCode, String error) {
            return new GradeResult(false, error, statusCode, null);
        }

        public static GradeResult ok(Map<String, Object> body) {
            return new GradeResult(true, null, 200, body);
        }
    }

    public GradeResult gradeSubmission(long submissionId, Map<String, Object> body) {
        if (body.get("points") == null) {
            return GradeResult.error(400, "points est obligatoire");
        }
        double points = ((Number) body.get("points")).doubleValue();
        String feedback = (String) body.get("feedback");

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT s.*, e.title, e.deadline, e.max_points, st.full_name, st.email, st.phone "
                        + "FROM submission s JOIN exercise e ON e.id = s.exercise_id JOIN student st ON st.id = s.student_id "
                        + "WHERE s.id = ?",
                submissionId);
        if (rows.isEmpty()) {
            return GradeResult.error(404, "Soumission introuvable");
        }
        Map<String, Object> row = rows.get(0);
        double max = ((BigDecimal) row.get("max_points")).doubleValue();
        if (points < 0 || points > max) {
            return GradeResult.error(400, "Les points doivent être entre 0 et " + max);
        }

        jdbcTemplate.update("UPDATE submission SET raw_points = ?, feedback = ?, graded_at = now() WHERE id = ?",
                points, feedback, submissionId);

        LocalDate deadline = row.get("deadline") == null ? null : ((java.sql.Date) row.get("deadline")).toLocalDate();
        LocalDateTime submittedAt = ((Timestamp) row.get("submitted_at")).toLocalDateTime();
        boolean late = deadline != null && submittedAt.toLocalDate().isAfter(deadline);

        long daysLate = GradingPolicy.computeDaysLate(deadline, submittedAt);
        double grade = GradingPolicy.computeGradeForSubmissionController(points, max, daysLate);

        String fullName = (String) row.get("full_name");
        String firstName = fullName.split(" ")[0];
        String title = (String) row.get("title");
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("notes@kilasy.test");
        message.setTo((String) row.get("email"));
        message.setSubject("Kilasy : nouvelle note pour " + title);
        String text = "Bonjour " + firstName + ",\n\n"
                + "Ta note pour « " + title + " » est disponible : " + grade + "/20.\n";
        if (feedback != null && !feedback.isBlank()) {
            text += "\nCommentaire de l'enseignant : " + feedback + "\n";
        }
        text += "\nL'équipe Kilasy";
        message.setText(text);
        mailSender.send(message);
        System.out.println("Email de note envoyé à " + row.get("email"));

        System.out.println("[SMS] " + row.get("phone") + " : Votre note pour « " + title
                + " » est disponible : " + String.valueOf(grade).replace('.', ',') + "/20.");

        Map<String, Object> result = new HashMap<>();
        result.put("id", submissionId);
        result.put("rawPoints", points);
        result.put("maxPoints", max);
        result.put("grade", grade);
        result.put("late", late);
        result.put("feedback", feedback);
        return GradeResult.ok(result);
    }
}

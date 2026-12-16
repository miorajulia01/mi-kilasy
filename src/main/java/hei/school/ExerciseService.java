package hei.school;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.jdbc.core.JdbcTemplate;

@Service
public class ExerciseService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Exercise> listExercises() {
        return jdbcTemplate.query("SELECT * FROM exercise ORDER BY deadline", (rs, i) -> {
            Exercise e = new Exercise();
            e.setId(rs.getLong("id"));
            e.setTeacherId(rs.getLong("teacher_id"));
            e.setTitle(rs.getString("title"));
            e.setDescription(rs.getString("description"));
            e.setMaxPoints(rs.getDouble("max_points"));
            e.setDeadline(rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate());
            int duration = rs.getInt("duration_minutes");
            e.setDurationMinutes(rs.wasNull() ? null : duration);
            return e;
        });
    }

    public Exercise getExerciseOrNull(long id) {
        List<Exercise> found = jdbcTemplate.query("SELECT * FROM exercise WHERE id = ?", (rs, i) -> {
            Exercise e = new Exercise();
            e.setId(rs.getLong("id"));
            e.setTeacherId(rs.getLong("teacher_id"));
            e.setTitle(rs.getString("title"));
            e.setDescription(rs.getString("description"));
            e.setMaxPoints(rs.getDouble("max_points"));
            e.setDeadline(rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate());
            int duration = rs.getInt("duration_minutes");
            e.setDurationMinutes(rs.wasNull() ? null : duration);
            return e;
        }, id);
        if (found.isEmpty()) {
            return null;
        }
        return found.get(0);
    }

    public static class CreateExerciseResult {
        public final boolean ok;
        public final String error;
        public final Map<String, Object> body;
        public final int statusCode;

        private CreateExerciseResult(boolean ok, String error, Map<String, Object> body, int statusCode) {
            this.ok = ok;
            this.error = error;
            this.body = body;
            this.statusCode = statusCode;
        }

        public static CreateExerciseResult badRequest(String error) {
            return new CreateExerciseResult(false, error, null, 400);
        }

        public static CreateExerciseResult created(Map<String, Object> body) {
            return new CreateExerciseResult(true, null, body, 201);
        }
    }

    public CreateExerciseResult createExercise(Map<String, Object> body) {
        String title = (String) body.get("title");
        if (title == null || title.trim().isEmpty()) {
            return CreateExerciseResult.badRequest("Le titre est obligatoire");
        }
        if (body.get("deadline") == null && body.get("durationMinutes") == null) {
            return CreateExerciseResult.badRequest("Il faut une échéance (format AAAA-MM-JJ), une durée en minutes, ou les deux");
        }
        LocalDate deadline = null;
        if (body.get("deadline") != null) {
            try {
                deadline = LocalDate.parse((String) body.get("deadline"));
            } catch (Exception ex) {
                return CreateExerciseResult.badRequest("L'échéance doit être au format AAAA-MM-JJ");
            }
            if (deadline.isBefore(LocalDate.now())) {
                return CreateExerciseResult.badRequest("L'échéance doit être dans le futur");
            }
        }
        Integer durationMinutes = null;
        if (body.get("durationMinutes") != null) {
            durationMinutes = ((Number) body.get("durationMinutes")).intValue();
            if (durationMinutes <= 0) {
                return CreateExerciseResult.badRequest("La durée doit être positive");
            }
        }
        double maxPoints = 20;
        if (body.get("maxPoints") != null) {
            maxPoints = ((Number) body.get("maxPoints")).doubleValue();
        }
        if (maxPoints <= 0) {
            return CreateExerciseResult.badRequest("Le barème doit être positif");
        }
        long teacherId = 1;
        if (body.get("teacherId") != null) {
            teacherId = ((Number) body.get("teacherId")).longValue();
        }

        jdbcTemplate.update(
                "INSERT INTO exercise (teacher_id, title, description, max_points, deadline, duration_minutes) VALUES (?, ?, ?, ?, ?, ?)",
                teacherId, title, body.get("description"), maxPoints,
                deadline == null ? null : Date.valueOf(deadline), durationMinutes);
        Long id = jdbcTemplate.queryForObject("SELECT max(id) FROM exercise", Long.class);

        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("title", title);
        result.put("maxPoints", maxPoints);
        result.put("deadline", deadline);
        result.put("durationMinutes", durationMinutes);
        System.out.println("Nouvel exercice créé : " + title + " (id " + id + ")");
        return CreateExerciseResult.created(result);
    }

    public static class StartResult {
        public final boolean ok;
        public final String error;
        public final int statusCode;
        public final Map<String, Object> body;

        private StartResult(boolean ok, String error, int statusCode, Map<String, Object> body) {
            this.ok = ok;
            this.error = error;
            this.statusCode = statusCode;
            this.body = body;
        }

        public static StartResult error(int statusCode, String error) {
            return new StartResult(false, error, statusCode, null);
        }

        public static StartResult ok(int statusCode, Map<String, Object> body) {
            return new StartResult(true, null, statusCode, body);
        }
    }

    public StartResult startExercise(long exerciseId, Map<String, Object> body) {
        if (body.get("studentId") == null) {
            return StartResult.error(400, "studentId est obligatoire");
        }
        long studentId = ((Number) body.get("studentId")).longValue();
        List<Map<String, Object>> exercises = jdbcTemplate.queryForList("SELECT * FROM exercise WHERE id = ?", exerciseId);
        if (exercises.isEmpty()) {
            return StartResult.error(404, "Exercice introuvable");
        }
        Integer duration = (Integer) exercises.get(0).get("duration_minutes");
        if (duration == null) {
            return StartResult.error(400, "Cet exercice n'est pas minuté");
        }
        if (jdbcTemplate.queryForList("SELECT * FROM student WHERE id = ?", studentId).isEmpty()) {
            return StartResult.error(404, "Étudiant introuvable");
        }
        List<Map<String, Object>> started = jdbcTemplate.queryForList(
                "SELECT started_at FROM exercise_start WHERE exercise_id = ? AND student_id = ?", exerciseId, studentId);
        LocalDateTime startedAt;
        int status;
        if (started.isEmpty()) {
            startedAt = LocalDateTime.now();
            jdbcTemplate.update("INSERT INTO exercise_start (exercise_id, student_id, started_at) VALUES (?, ?, ?)",
                    exerciseId, studentId, java.sql.Timestamp.valueOf(startedAt));
            status = 201;
        } else {
            startedAt = ((java.sql.Timestamp) started.get(0).get("started_at")).toLocalDateTime();
            status = 200;
        }
        Map<String, Object> result = new HashMap<>();
        result.put("exerciseId", exerciseId);
        result.put("studentId", studentId);
        result.put("startedAt", startedAt);
        result.put("durationMinutes", duration);
        result.put("endsAt", startedAt.plusMinutes(duration));
        return StartResult.ok(status, result);
    }
}

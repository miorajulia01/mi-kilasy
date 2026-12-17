package hei.school.repository.jdbc;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hei.school.model.Exercise;
import hei.school.model.ExerciseRow;
import hei.school.model.ExerciseStart;
import hei.school.repository.ExerciseRepository;

@Repository
public class JdbcExerciseRepository implements ExerciseRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcExerciseRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Exercise> findAll() {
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

    @Override
    public Optional<Exercise> findById(long id) {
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
        return found.stream().findFirst();
    }

    @Override
    public Optional<ExerciseRow> findRowById(long id) {
        List<ExerciseRow> rows = jdbcTemplate.query(
                "SELECT id, title, deadline, duration_minutes FROM exercise WHERE id = ?",
                (rs, i) -> new ExerciseRow(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate(),
                        (Integer) rs.getObject("duration_minutes")),
                id);
        return rows.stream().findFirst();
    }

    @Override
    public boolean studentExists(long studentId) {
        Integer count = jdbcTemplate.queryForObject("SELECT count(*) FROM student WHERE id = ?", Integer.class, studentId);
        return count != null && count > 0;
    }

    @Override
    public Optional<ExerciseStart> findStart(long exerciseId, long studentId) {
        List<ExerciseStart> rows = jdbcTemplate.query(
                "SELECT exercise_id, student_id, started_at FROM exercise_start WHERE exercise_id = ? AND student_id = ?",
                (rs, i) -> new ExerciseStart(
                        rs.getLong("exercise_id"),
                        rs.getLong("student_id"),
                        ((Timestamp) rs.getObject("started_at")).toLocalDateTime()),
                exerciseId, studentId);
        return rows.stream().findFirst();
    }

    @Override
    public void insertStart(long exerciseId, long studentId, LocalDateTime startedAt) {
        jdbcTemplate.update("INSERT INTO exercise_start (exercise_id, student_id, started_at) VALUES (?, ?, ?)",
                exerciseId, studentId, Timestamp.valueOf(startedAt));
    }

    @Override
    public void insertExercise(long teacherId, String title, String description, double maxPoints,
                               Date deadline, Integer durationMinutes) {
        jdbcTemplate.update(
                "INSERT INTO exercise (teacher_id, title, description, max_points, deadline, duration_minutes) VALUES (?, ?, ?, ?, ?, ?)",
                teacherId, title, description, maxPoints, deadline, durationMinutes);
    }

    @Override
    public Long findMaxExerciseId() {
        return jdbcTemplate.queryForObject("SELECT max(id) FROM exercise", Long.class);
    }
}

package hei.school;

import java.sql.Date;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcExerciseRepository implements ExerciseRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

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
    public Exercise findById(long id) {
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

    @Override
    public List<Map<String, Object>> findRowsById(long id) {
        return jdbcTemplate.queryForList("SELECT * FROM exercise WHERE id = ?", id);
    }

    @Override
    public boolean studentExists(long studentId) {
        return !jdbcTemplate.queryForList("SELECT * FROM student WHERE id = ?", studentId).isEmpty();
    }

    @Override
    public List<Map<String, Object>> findStart(long exerciseId, long studentId) {
        return jdbcTemplate.queryForList(
                "SELECT started_at FROM exercise_start WHERE exercise_id = ? AND student_id = ?", exerciseId, studentId);
    }

    @Override
    public void insertStart(long exerciseId, long studentId, java.sql.Timestamp startedAt) {
        jdbcTemplate.update("INSERT INTO exercise_start (exercise_id, student_id, started_at) VALUES (?, ?, ?)",
                exerciseId, studentId, startedAt);
    }

    @Override
    public void insertExercise(long teacherId, String title, Object description, double maxPoints,
                               Object deadline, Integer durationMinutes) {
        jdbcTemplate.update(
                "INSERT INTO exercise (teacher_id, title, description, max_points, deadline, duration_minutes) VALUES (?, ?, ?, ?, ?, ?)",
                teacherId, title, description, maxPoints, deadline, durationMinutes);
    }

    @Override
    public Long findMaxExerciseId() {
        return jdbcTemplate.queryForObject("SELECT max(id) FROM exercise", Long.class);
    }
}

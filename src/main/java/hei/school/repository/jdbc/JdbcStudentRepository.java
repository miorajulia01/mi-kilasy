package hei.school.repository.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hei.school.model.StudentRow;
import hei.school.model.TranscriptRow;
import hei.school.repository.StudentRepository;

@Repository
public class JdbcStudentRepository implements StudentRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcStudentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<StudentRow> findAll() {
        return jdbcTemplate.query(
                "SELECT id, reference, full_name, email, phone, cohort FROM student ORDER BY full_name",
                (rs, i) -> mapStudent(rs));
    }

    @Override
    public List<TranscriptRow> findTranscriptRows(long studentId) {
        return jdbcTemplate.query(
                "SELECT e.title, e.deadline, e.duration_minutes, e.max_points, s.id AS submission_id, s.submitted_at, s.raw_points, s.feedback, es.started_at "
                        + "FROM exercise e LEFT JOIN submission s ON s.exercise_id = e.id AND s.student_id = ? "
                        + "LEFT JOIN exercise_start es ON es.exercise_id = e.id AND es.student_id = ? "
                        + "ORDER BY e.deadline",
                (rs, i) -> new TranscriptRow(
                        rs.getString("title"),
                        rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate(),
                        (Integer) rs.getObject("duration_minutes"),
                        (java.math.BigDecimal) rs.getObject("max_points"),
                        (Long) rs.getObject("submission_id"),
                        rs.getTimestamp("submitted_at") == null ? null : rs.getTimestamp("submitted_at").toLocalDateTime(),
                        (java.math.BigDecimal) rs.getObject("raw_points"),
                        rs.getString("feedback"),
                        rs.getTimestamp("started_at") == null ? null : rs.getTimestamp("started_at").toLocalDateTime()),
                studentId, studentId);
    }

    @Override
    public Optional<StudentRow> findStudentById(long studentId) {
        List<StudentRow> rows = jdbcTemplate.query("SELECT * FROM student WHERE id = ?",
                (rs, i) -> mapStudent(rs), studentId);
        return rows.stream().findFirst();
    }

    private StudentRow mapStudent(ResultSet rs) throws SQLException {
        return new StudentRow(
                rs.getLong("id"),
                rs.getString("reference"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("cohort"));
    }
}

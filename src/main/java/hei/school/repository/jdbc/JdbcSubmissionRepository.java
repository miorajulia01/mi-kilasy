package hei.school.repository.jdbc;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hei.school.model.SubmissionForGrading;
import hei.school.model.SubmissionView;
import hei.school.repository.SubmissionRepository;

@Repository
public class JdbcSubmissionRepository implements SubmissionRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcSubmissionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public int countByExerciseAndStudent(long exerciseId, long studentId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM submission WHERE exercise_id = ? AND student_id = ?", Integer.class, exerciseId, studentId);
        return count == null ? 0 : count;
    }

    @Override
    public void insertSubmission(long exerciseId, long studentId, String content, String repoUrl, LocalDateTime submittedAt) {
        jdbcTemplate.update(
                "INSERT INTO submission (exercise_id, student_id, content, repo_url, submitted_at) VALUES (?, ?, ?, ?, ?)",
                exerciseId, studentId, content, repoUrl, Timestamp.valueOf(submittedAt));
    }

    @Override
    public Long findMaxSubmissionId() {
        return jdbcTemplate.queryForObject("SELECT max(id) FROM submission", Long.class);
    }

    @Override
    public Optional<SubmissionView> findSubmissionWithExercise(long submissionId) {
        List<SubmissionView> rows = jdbcTemplate.query(
                "SELECT s.*, e.title, e.deadline, e.max_points FROM submission s JOIN exercise e ON e.id = s.exercise_id WHERE s.id = ?",
                (rs, i) -> new SubmissionView(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getLong("student_id"),
                        rs.getString("content"),
                        rs.getString("repo_url"),
                        ((Timestamp) rs.getObject("submitted_at")).toLocalDateTime(),
                        rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate(),
                        (BigDecimal) rs.getObject("max_points"),
                        (BigDecimal) rs.getObject("raw_points"),
                        rs.getString("feedback")),
                submissionId);
        return rows.stream().findFirst();
    }

    @Override
    public Optional<SubmissionForGrading> findSubmissionForGrading(long submissionId) {
        List<SubmissionForGrading> rows = jdbcTemplate.query(
                "SELECT s.*, e.title, e.deadline, e.max_points, st.full_name, st.email, st.phone "
                        + "FROM submission s JOIN exercise e ON e.id = s.exercise_id JOIN student st ON st.id = s.student_id "
                        + "WHERE s.id = ?",
                (rs, i) -> new SubmissionForGrading(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate(),
                        (BigDecimal) rs.getObject("max_points"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        ((Timestamp) rs.getObject("submitted_at")).toLocalDateTime()),
                submissionId);
        return rows.stream().findFirst();
    }

    @Override
    public void updateGrade(long submissionId, double points, String feedback) {
        jdbcTemplate.update("UPDATE submission SET raw_points = ?, feedback = ?, graded_at = now() WHERE id = ?",
                points, feedback, submissionId);
    }
}

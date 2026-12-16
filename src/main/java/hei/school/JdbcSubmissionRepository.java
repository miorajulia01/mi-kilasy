package hei.school;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcSubmissionRepository implements SubmissionRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public int countByExerciseAndStudent(long exerciseId, long studentId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM submission WHERE exercise_id = ? AND student_id = ?", Integer.class, exerciseId, studentId);
        return count == null ? 0 : count;
    }

    @Override
    public void insertSubmission(long exerciseId, long studentId, String content, String repoUrl, java.sql.Timestamp submittedAt) {
        jdbcTemplate.update(
                "INSERT INTO submission (exercise_id, student_id, content, repo_url, submitted_at) VALUES (?, ?, ?, ?, ?)",
                exerciseId, studentId, content, repoUrl, submittedAt);
    }

    @Override
    public Long findMaxSubmissionId() {
        return jdbcTemplate.queryForObject("SELECT max(id) FROM submission", Long.class);
    }

    @Override
    public List<Map<String, Object>> findSubmissionWithExercise(long submissionId) {
        return jdbcTemplate.queryForList(
                "SELECT s.*, e.title, e.deadline, e.max_points FROM submission s JOIN exercise e ON e.id = s.exercise_id WHERE s.id = ?",
                submissionId);
    }

    @Override
    public List<Map<String, Object>> findSubmissionForGrading(long submissionId) {
        return jdbcTemplate.queryForList(
                "SELECT s.*, e.title, e.deadline, e.max_points, st.full_name, st.email, st.phone "
                        + "FROM submission s JOIN exercise e ON e.id = s.exercise_id JOIN student st ON st.id = s.student_id "
                        + "WHERE s.id = ?",
                submissionId);
    }

    @Override
    public void updateGrade(long submissionId, double points, String feedback) {
        jdbcTemplate.update("UPDATE submission SET raw_points = ?, feedback = ?, graded_at = now() WHERE id = ?",
                points, feedback, submissionId);
    }
}

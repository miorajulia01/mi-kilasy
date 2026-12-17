package hei.school.repository.jdbc;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hei.school.model.GradeExportRow;
import hei.school.repository.CsvExportRepository;

@Repository
public class JdbcCsvExportRepository implements CsvExportRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcCsvExportRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<GradeExportRow> findGradeExportRows() {
        return jdbcTemplate.query(
                "SELECT st.reference, st.full_name, st.email, st.cohort, e.title, e.deadline, s.submitted_at, s.raw_points, e.max_points, "
                        + "(s.submitted_at::date > e.deadline) AS late "
                        + "FROM submission s JOIN student st ON st.id = s.student_id JOIN exercise e ON e.id = s.exercise_id "
                        + "ORDER BY st.full_name, e.deadline",
                (rs, i) -> mapRow(rs));
    }

    private GradeExportRow mapRow(ResultSet rs) throws SQLException {
        return new GradeExportRow(
                rs.getString("reference"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("cohort"),
                rs.getString("title"),
                rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate(),
                rs.getTimestamp("submitted_at") == null ? null : rs.getTimestamp("submitted_at").toLocalDateTime(),
                (BigDecimal) rs.getObject("raw_points"),
                (BigDecimal) rs.getObject("max_points"),
                (Boolean) rs.getObject("late"));
    }
}

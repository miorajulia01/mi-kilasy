package hei.school.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import hei.school.model.StudentRow;
import hei.school.model.TranscriptRow;
import hei.school.repository.StudentRepository;

/**
 * Grade transcript of a student.
 */
@Component
public class GradeReport {

    private final StudentRepository studentRepository;

    public GradeReport(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Map<String, Object> build(long studentId) {
        StudentRow student = studentRepository.findStudentById(studentId).orElse(null);
        if (student == null) {
            return null;
        }

        List<TranscriptRow> rows = studentRepository.findTranscriptRows(studentId);

        List<Map<String, Object>> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int graded = 0;
        for (TranscriptRow row : rows) {
            Map<String, Object> line = new LinkedHashMap<>();
            LocalDate deadline = row.deadline();
            line.put("exercise", row.title());
            line.put("deadline", deadline);
            if (row.durationMinutes() != null) {
                line.put("durationMinutes", row.durationMinutes());
            }

            if (row.submissionId() == null) {
                if (deadline != null && deadline.isBefore(LocalDate.now())) {
                    line.put("status", "NON RENDU");
                } else {
                    line.put("status", "À RENDRE");
                }
                line.put("grade", null);
            } else {
                LocalDateTime submittedAt = row.submittedAt();
                line.put("submittedAt", submittedAt);
                line.put("late", deadline != null && submittedAt.toLocalDate().isAfter(deadline));
                if (row.durationMinutes() != null && row.startedAt() != null) {
                    line.put("timeUsedMinutes", java.time.Duration.between(row.startedAt(), submittedAt).toMinutes());
                }
                if (row.rawPoints() == null) {
                    line.put("status", "EN ATTENTE DE CORRECTION");
                    line.put("grade", null);
                } else {
                    BigDecimal raw = row.rawPoints();
                    BigDecimal max = row.maxPoints();
                    long daysLate = GradingPolicy.computeDaysLate(deadline, submittedAt);
                    BigDecimal grade = GradingPolicy.computeGradeForGradeReport(raw, max, daysLate);
                    line.put("status", "CORRIGÉ");
                    line.put("grade", grade);
                    line.put("feedback", row.feedback());
                    total = total.add(grade);
                    graded++;
                }
            }
            lines.add(line);
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("reference", student.reference());
        report.put("student", student.fullName());
        report.put("email", student.email());
        report.put("cohort", student.cohort());
        report.put("exercises", lines);
        report.put("average", graded == 0 ? null : total.divide(new BigDecimal(graded), 2, RoundingMode.HALF_UP));
        return report;
    }
}

package hei.school.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Données lues pour GET /submissions/{id}. */
public record SubmissionView(
        long id,
        String exerciseTitle,
        long studentId,
        String content,
        String repoUrl,
        LocalDateTime submittedAt,
        LocalDate deadline,
        BigDecimal maxPoints,
        BigDecimal rawPoints,
        String feedback) {
}

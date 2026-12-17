package hei.school.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Données lues pour PUT /submissions/{id}/grade. */
public record SubmissionForGrading(
        long id,
        String exerciseTitle,
        LocalDate deadline,
        BigDecimal maxPoints,
        String fullName,
        String email,
        String phone,
        LocalDateTime submittedAt) {
}

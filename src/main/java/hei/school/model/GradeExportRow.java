package hei.school.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Ligne brute de l'export CSV des notes. */
public record GradeExportRow(
        String reference,
        String fullName,
        String email,
        String cohort,
        String title,
        LocalDate deadline,
        LocalDateTime submittedAt,
        BigDecimal rawPoints,
        BigDecimal maxPoints,
        Boolean late) {
}

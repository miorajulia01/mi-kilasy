package hei.school;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Ligne brute utilisée pour construire un relevé de notes. */
public record TranscriptRow(
        String title,
        LocalDate deadline,
        Integer durationMinutes,
        BigDecimal maxPoints,
        Long submissionId,
        LocalDateTime submittedAt,
        BigDecimal rawPoints,
        String feedback,
        LocalDateTime startedAt) {
}

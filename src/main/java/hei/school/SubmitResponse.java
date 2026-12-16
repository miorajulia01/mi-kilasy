package hei.school;

import java.time.LocalDateTime;

/** Réponse renvoyée après une soumission. */
public record SubmitResponse(Long id, LocalDateTime submittedAt, boolean late, String message) {
}

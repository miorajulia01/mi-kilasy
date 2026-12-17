package hei.school.dto;

import java.time.LocalDateTime;

/** Réponse renvoyée après démarrage d'un exercice minuté. */
public record StartExerciseResponse(
        long exerciseId,
        long studentId,
        LocalDateTime startedAt,
        int durationMinutes,
        LocalDateTime endsAt) {
}

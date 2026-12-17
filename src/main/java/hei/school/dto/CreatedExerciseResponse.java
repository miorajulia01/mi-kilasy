package hei.school.dto;

import java.time.LocalDate;

/** Réponse renvoyée après création d'un exercice. */
public record CreatedExerciseResponse(
        Long id,
        String title,
        double maxPoints,
        LocalDate deadline,
        Integer durationMinutes) {
}

package hei.school.model;

import java.time.LocalDateTime;

/** Représente un démarrage d'exercice par un étudiant. */
public record ExerciseStart(long exerciseId, long studentId, LocalDateTime startedAt) {
}

package hei.school.model;

import java.time.LocalDate;

/** Représente une ligne de la table exercise pour les cas d'usage qui ont besoin des données brutes. */
public record ExerciseRow(Long id, String title, LocalDate deadline, Integer durationMinutes) {
}

package hei.school;

/** Réponse renvoyée après notation d'une soumission. */
public record GradeResponse(
        long id,
        double rawPoints,
        double maxPoints,
        double grade,
        boolean late,
        String feedback) {
}

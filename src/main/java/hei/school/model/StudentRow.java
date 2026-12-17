package hei.school.model;

/** Données d'un étudiant. */
public record StudentRow(
        long id,
        String reference,
        String fullName,
        String email,
        String phone,
        String cohort) {
}

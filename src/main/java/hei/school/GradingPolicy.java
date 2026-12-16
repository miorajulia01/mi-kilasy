package hei.school;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Centralise les calculs de note/pénalité (à utiliser progressivement pour supprimer les duplications).
 */
public final class GradingPolicy {

    private GradingPolicy() {
    }

    public static long computeDaysLate(LocalDate deadline, LocalDateTime submittedAt) {
        if (deadline == null) {
            return 0;
        }
        long minutesLate = Duration.between(deadline.plusDays(1).atStartOfDay(), submittedAt).toMinutes();
        if (minutesLate <= 0) {
            return 0;
        }
        return (minutesLate + 1439) / 1440;
    }

    /**
     * Comportement actuel de SubmissionController (get/grade): penalty = min(daysLate*10%, 50%), grade sur 20
     * avec Math.round(...*10)/10.0 (arrondi à 1 décimale, style Math.round).
     */
    public static double computeGradeForSubmissionController(double rawPoints, double maxPoints, long daysLate) {
        double penalty = Math.min(daysLate * 0.10, 0.50);
        return Math.round(rawPoints / maxPoints * 20.0 * (1.0 - penalty) * 10.0) / 10.0;
    }

    /**
     * Comportement actuel de GradeReport: penalty = min(daysLate,5)*0.1, grade = raw/max*20*(1-penalty)
     * arrondi à 1 décimale avec HALF_UP (via BigDecimal dans l'impl actuelle).
     */
    public static BigDecimal computeGradeForGradeReport(BigDecimal rawPoints, BigDecimal maxPoints, long daysLate) {
        BigDecimal penalty = BigDecimal.valueOf(Math.min(daysLate, 5)).multiply(new BigDecimal("0.1"));
        BigDecimal grade = rawPoints.multiply(new BigDecimal("20"))
                .divide(maxPoints, 1, RoundingMode.HALF_UP)
                .multiply(BigDecimal.ONE.subtract(penalty))
                .setScale(1, RoundingMode.HALF_UP);
        return grade;
    }

    /**
     * Comportement actuel de CsvExport: n = raw/max*20*(1 - min(daysLate*0.10,0.50)), puis floor(n*10)/10.
     */
    public static double computeGradeForCsvExport(double rawPoints, double maxPoints, long daysLate) {
        double n = rawPoints / maxPoints * 20.0;
        n = n * (1.0 - Math.min(daysLate * 0.10, 0.50));
        n = Math.floor(n * 10.0) / 10.0;
        return n;
    }
}

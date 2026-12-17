package hei.school.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import hei.school.repository.CsvExportRepository;
import hei.school.model.GradeExportRow;
import hei.school.service.GradingPolicy;

/**
 * Grades export for the registrar's office (opened in Excel, semicolon separator).
 */
@RestController
public class CsvExport {

    private final CsvExportRepository csvExportRepository;

    public CsvExport(CsvExportRepository csvExportRepository) {
        this.csvExportRepository = csvExportRepository;
    }

    @GetMapping("/exports/grades.csv")
    public ResponseEntity<String> export() {
        StringBuilder csv = new StringBuilder();
        csv.append("reference;etudiant;email;promotion;exercice;echeance;soumis_le;en_retard;note_sur_20\n");
        for (GradeExportRow row : csvExportRepository.findGradeExportRows()) {
            String note = "";
            if (row.rawPoints() != null) {
                double raw = row.rawPoints().doubleValue();
                double max = row.maxPoints().doubleValue();
                LocalDate deadline = row.deadline();
                LocalDateTime submittedAt = row.submittedAt();
                long daysLate = GradingPolicy.computeDaysLate(deadline, submittedAt);
                double n = GradingPolicy.computeGradeForCsvExport(raw, max, daysLate);
                note = String.valueOf(n).replace('.', ',');
            }
            csv.append(row.reference()).append(';')
                    .append(row.fullName()).append(';')
                    .append(row.email()).append(';')
                    .append(row.cohort()).append(';')
                    .append(row.title()).append(';')
                    .append(row.deadline() == null ? "" : row.deadline()).append(';')
                    .append(row.submittedAt()).append(';')
                    .append(Boolean.TRUE.equals(row.late()) ? "oui" : "non").append(';')
                    .append(note).append('\n');
        }

        return ResponseEntity.ok()
                .header("Content-Type", "text/csv; charset=UTF-8")
                .header("Content-Disposition", "attachment; filename=\"notes-kilasy.csv\"")
                .body(csv.toString());
    }
}

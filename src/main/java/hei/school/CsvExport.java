package hei.school;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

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
        List<Map<String, Object>> rows = csvExportRepository.findGradeExportRows();

        StringBuilder csv = new StringBuilder();
        csv.append("reference;etudiant;email;promotion;exercice;echeance;soumis_le;en_retard;note_sur_20\n");
        for (Map<String, Object> row : rows) {
            String note = "";
            if (row.get("raw_points") != null) {
                double raw = ((BigDecimal) row.get("raw_points")).doubleValue();
                double max = ((BigDecimal) row.get("max_points")).doubleValue();
                LocalDate deadline = row.get("deadline") == null ? null
                        : ((java.sql.Date) row.get("deadline")).toLocalDate();
                LocalDateTime submittedAt = ((java.sql.Timestamp) row.get("submitted_at")).toLocalDateTime();
                long daysLate = GradingPolicy.computeDaysLate(deadline, submittedAt);
                double n = GradingPolicy.computeGradeForCsvExport(raw, max, daysLate);
                note = String.valueOf(n).replace('.', ',');
            }
            csv.append(row.get("reference")).append(';')
                    .append(row.get("full_name")).append(';')
                    .append(row.get("email")).append(';')
                    .append(row.get("cohort")).append(';')
                    .append(row.get("title")).append(';')
                    .append(row.get("deadline") == null ? "" : row.get("deadline")).append(';')
                    .append(row.get("submitted_at")).append(';')
                    .append(Boolean.TRUE.equals(row.get("late")) ? "oui" : "non").append(';')
                    .append(note).append('\n');
        }

        return ResponseEntity.ok()
                .header("Content-Type", "text/csv; charset=UTF-8")
                .header("Content-Disposition", "attachment; filename=\"notes-kilasy.csv\"")
                .body(csv.toString());
    }
}

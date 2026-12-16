package hei.school;

import java.util.List;

/**
 * Port (abstraction) pour les lignes de l'export CSV des notes.
 */
public interface CsvExportRepository {
    List<GradeExportRow> findGradeExportRows();
}

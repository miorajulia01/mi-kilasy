package hei.school.repository;

import java.util.List;

import hei.school.model.GradeExportRow;

/**
 * Port (abstraction) pour les lignes de l'export CSV des notes.
 */
public interface CsvExportRepository {
    List<GradeExportRow> findGradeExportRows();
}

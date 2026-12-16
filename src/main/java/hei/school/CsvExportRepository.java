package hei.school;

import java.util.List;
import java.util.Map;

/**
 * Port (abstraction) pour les lignes de l'export CSV des notes.
 */
public interface CsvExportRepository {
    List<Map<String, Object>> findGradeExportRows();
}

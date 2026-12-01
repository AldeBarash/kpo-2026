package studying.gateway.dto;

/**
 * Итог сдачи: сохранённая сдача и отчёт о сборке.
 *
 * @param submission данные сдачи из сервиса хранения
 * @param report отчёт из сервиса анализа
 */
public record SubmissionResult(StoredSubmission submission,
                               AnalysisReport report) {
}

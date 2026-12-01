package studying.analysis.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import studying.analysis.entity.BuildReport;

/**
 * Отчёт о сборке для клиента.
 *
 * @param submissionId идентификатор сдачи
 * @param studentName имя студента
 * @param assignmentId идентификатор задания
 * @param success флаг успеха
 * @param status статус: SUCCESS или FAILED
 * @param details результаты проверок, по строке на проверку
 * @param analyzedAt время проверки
 */
public record ReportResponse(UUID submissionId,
                             String studentName,
                             String assignmentId,
                             boolean success,
                             String status,
                             List<String> details,
                             Instant analyzedAt) {
    /**
     * Создаёт ответ по сохранённому отчёту.
     *
     * @param report отчёт
     * @return данные для клиента
     */
    public static ReportResponse from(final BuildReport report) {
        return new ReportResponse(report.getSubmissionId(),
                report.getStudentName(),
                report.getAssignmentId(),
                report.isSuccess(),
                report.getStatus(),
                List.of(report.getDetails()
                        .split(BuildReport.DETAILS_SEPARATOR)),
                report.getAnalyzedAt());
    }
}

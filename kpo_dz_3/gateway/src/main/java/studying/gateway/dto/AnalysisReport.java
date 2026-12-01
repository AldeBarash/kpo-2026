package studying.gateway.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Отчёт о сборке из сервиса анализа.
 *
 * @param submissionId идентификатор сдачи
 * @param studentName имя студента
 * @param assignmentId идентификатор задания
 * @param success флаг успеха
 * @param status статус: SUCCESS или FAILED
 * @param details результаты проверок, по строке на проверку
 * @param analyzedAt время проверки
 */
public record AnalysisReport(UUID submissionId,
                             String studentName,
                             String assignmentId,
                             boolean success,
                             String status,
                             List<String> details,
                             Instant analyzedAt) {
}

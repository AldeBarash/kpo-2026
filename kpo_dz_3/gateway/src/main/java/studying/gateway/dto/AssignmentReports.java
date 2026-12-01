package studying.gateway.dto;

import java.util.List;

/**
 * Отчёты по заданию со сводкой для преподавателя.
 *
 * @param assignmentId идентификатор задания
 * @param total сколько сдач проверено
 * @param successful сколько прошли проверку
 * @param failed сколько не прошли
 * @param reports отчёты по каждой сдаче
 */
public record AssignmentReports(String assignmentId,
                                long total,
                                long successful,
                                long failed,
                                List<AnalysisReport> reports) {
}

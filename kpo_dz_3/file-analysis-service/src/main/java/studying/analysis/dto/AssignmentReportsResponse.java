package studying.analysis.dto;

import java.util.List;
import studying.analysis.entity.BuildReport;

/**
 * Отчёты по заданию со сводкой для преподавателя.
 *
 * @param assignmentId идентификатор задания
 * @param total сколько сдач проверено
 * @param successful сколько прошли проверку
 * @param failed сколько не прошли
 * @param reports отчёты по каждой сдаче
 */
public record AssignmentReportsResponse(String assignmentId,
                                        long total,
                                        long successful,
                                        long failed,
                                        List<ReportResponse> reports) {
    /**
     * Собирает ответ и считает сводку.
     *
     * @param assignmentId идентификатор задания
     * @param reports отчёты задания
     * @return данные для клиента
     */
    public static AssignmentReportsResponse from(
            final String assignmentId, final List<BuildReport> reports) {
        final long successful = reports.stream()
                .filter(BuildReport::isSuccess)
                .count();
        return new AssignmentReportsResponse(assignmentId, reports.size(),
                successful, reports.size() - successful,
                reports.stream().map(ReportResponse::from).toList());
    }
}

package studying.analysis.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import studying.analysis.entity.BuildReport;

/** Доступ к отчётам о сборке. */
public interface BuildReportRepository
        extends JpaRepository<BuildReport, UUID> {
    /**
     * Ищет отчёт по идентификатору сдачи.
     *
     * @param submissionId идентификатор сдачи
     * @return отчёт, если он есть
     */
    Optional<BuildReport> findBySubmissionId(UUID submissionId);

    /**
     * Возвращает отчёты задания от старых к новым.
     *
     * @param assignmentId идентификатор задания
     * @return список отчётов
     */
    List<BuildReport> findByAssignmentIdOrderByAnalyzedAtAsc(
            String assignmentId);
}

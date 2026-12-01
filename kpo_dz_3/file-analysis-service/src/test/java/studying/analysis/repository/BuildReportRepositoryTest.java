package studying.analysis.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import studying.analysis.entity.BuildReport;

/** Проверяет, что сущность совпадает с таблицей из миграции. */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Репозиторий отчётов о сборке")
class BuildReportRepositoryTest {
    private static final Instant NOON = Instant.parse("2026-11-29T12:00:00Z");

    @DisplayName("сохраняет отчёт и находит его по идентификатору сдачи")
    @Test
    void findsBySubmissionId(
            @Autowired final BuildReportRepository repository) {
        final UUID submissionId = UUID.randomUUID();
        repository.save(report(submissionId, "HW-find", NOON));

        final Optional<BuildReport> found =
                repository.findBySubmissionId(submissionId);

        assertTrue(found.isPresent());
        assertEquals("Анна", found.get().getStudentName());
        assertEquals("SUCCESS", found.get().getStatus());
    }

    @DisplayName("возвращает отчёты задания от старых к новым")
    @Test
    void ordersByAnalysisTime(
            @Autowired final BuildReportRepository repository) {
        final BuildReport later = report(UUID.randomUUID(), "HW-order", NOON);
        final BuildReport earlier = report(UUID.randomUUID(), "HW-order",
                NOON.minusSeconds(60));
        repository.save(later);
        repository.save(earlier);

        final List<BuildReport> reports =
                repository.findByAssignmentIdOrderByAnalyzedAtAsc("HW-order");

        assertEquals(2, reports.size());
        assertEquals(earlier.getId(), reports.get(0).getId());
        assertEquals(later.getId(), reports.get(1).getId());
    }

    @DisplayName("не даёт создать второй отчёт для той же сдачи")
    @Test
    void rejectsDuplicateSubmission(
            @Autowired final BuildReportRepository repository) {
        final UUID submissionId = UUID.randomUUID();
        repository.saveAndFlush(report(submissionId, "HW-dup", NOON));

        assertThrows(DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(
                        report(submissionId, "HW-dup", NOON)));
    }

    private static BuildReport report(final UUID submissionId,
                                      final String assignmentId,
                                      final Instant analyzedAt) {
        return new BuildReport(UUID.randomUUID(), submissionId, "Анна",
                assignmentId, true, "SUCCESS", "всё хорошо", analyzedAt);
    }
}

package studying.analysis.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import studying.analysis.check.BuildCheck;
import studying.analysis.check.BuildFileCheck;
import studying.analysis.check.MainMethodCheck;
import studying.analysis.check.NonEmptyFileCheck;
import studying.analysis.check.Zips;
import studying.analysis.check.ZipArchiveCheck;
import studying.analysis.entity.BuildReport;
import studying.analysis.exception.ApplicationErrorCode;
import studying.analysis.exception.ApplicationException;
import studying.analysis.repository.BuildReportRepository;

/** Тесты сервиса анализа: репозиторий подменён, правила настоящие. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Сервис анализа сдач")
class AnalysisServiceTest {
    private static final UUID SUBMISSION_ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-11-29T12:00:00Z");
    private static final byte[] GOOD_PROJECT = Zips.zip(
            "app/build.gradle.kts", "",
            "app/src/main/java/App.java", "class App { void main() { } }");

    @Mock
    private BuildReportRepository repository;

    private AnalysisService service;

    @BeforeEach
    void setUp() {
        final List<BuildCheck> checks = List.of(new NonEmptyFileCheck(),
                new ZipArchiveCheck(), new BuildFileCheck(),
                new MainMethodCheck());
        service = new AnalysisService(repository, checks,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @DisplayName("корректный проект: все проверки пройдены, статус SUCCESS")
    @Test
    void analyzesGoodProject() {
        stubNewReport();

        final BuildReport report = service.analyze(SUBMISSION_ID, "Анна",
                "ДЗ-1", GOOD_PROJECT);

        assertTrue(report.isSuccess());
        assertEquals("SUCCESS", report.getStatus());
        assertEquals(4, report.getDetails()
                .split(BuildReport.DETAILS_SEPARATOR).length);
        assertFalse(report.getDetails().contains("[FAIL]"));
        assertEquals("Анна", report.getStudentName());
        assertEquals(NOW, report.getAnalyzedAt());
    }

    @DisplayName("пустой файл: все проверки провалены, статус FAILED")
    @Test
    void analyzesEmptyFile() {
        stubNewReport();

        final BuildReport report = service.analyze(SUBMISSION_ID, "Анна",
                "ДЗ-1", new byte[0]);

        assertFalse(report.isSuccess());
        assertEquals("FAILED", report.getStatus());
        assertTrue(report.getDetails().contains("[FAIL] Файл не пустой"));
    }

    @DisplayName("повторный анализ сохраняет отчёт под прежним id")
    @Test
    void reusesReportIdOnReanalysis() {
        final UUID existingId = UUID.randomUUID();
        final BuildReport old = new BuildReport(existingId, SUBMISSION_ID,
                "Анна", "ДЗ-1", false, "FAILED", "старое",
                NOW.minusSeconds(60));
        when(repository.findBySubmissionId(SUBMISSION_ID))
                .thenReturn(Optional.of(old));
        when(repository.save(any(BuildReport.class)))
                .thenAnswer(call -> call.getArgument(0));

        final BuildReport report = service.analyze(SUBMISSION_ID, "Анна",
                "ДЗ-1", GOOD_PROJECT);

        assertEquals(existingId, report.getId());
        assertTrue(report.isSuccess());
    }

    @DisplayName("пустое имя студента отклоняется с VALIDATION_ERROR")
    @Test
    void rejectsBlankStudent() {
        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.analyze(SUBMISSION_ID, " ", "ДЗ-1",
                        GOOD_PROJECT));

        assertEquals(ApplicationErrorCode.VALIDATION_ERROR, ex.getCode());
    }

    @DisplayName("слишком длинный идентификатор задания отклоняется")
    @Test
    void rejectsTooLongAssignment() {
        final String tooLong = "x".repeat(256);

        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.analyze(SUBMISSION_ID, "Анна", tooLong,
                        GOOD_PROJECT));

        assertEquals(ApplicationErrorCode.VALIDATION_ERROR, ex.getCode());
    }

    @DisplayName("возвращает отчёт по сдаче")
    @Test
    void returnsReport() {
        final BuildReport report = sample();
        when(repository.findBySubmissionId(SUBMISSION_ID))
                .thenReturn(Optional.of(report));

        assertSame(report, service.getBySubmission(SUBMISSION_ID));
    }

    @DisplayName("неизвестная сдача даёт REPORT_NOT_FOUND")
    @Test
    void throwsWhenReportMissing() {
        when(repository.findBySubmissionId(SUBMISSION_ID))
                .thenReturn(Optional.empty());

        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.getBySubmission(SUBMISSION_ID));

        assertEquals(ApplicationErrorCode.REPORT_NOT_FOUND, ex.getCode());
    }

    @DisplayName("возвращает отчёты задания из репозитория")
    @Test
    void listsByAssignment() {
        final List<BuildReport> reports = List.of(sample());
        when(repository.findByAssignmentIdOrderByAnalyzedAtAsc("ДЗ-1"))
                .thenReturn(reports);

        assertEquals(reports, service.listByAssignment("ДЗ-1"));
    }

    private void stubNewReport() {
        when(repository.findBySubmissionId(SUBMISSION_ID))
                .thenReturn(Optional.empty());
        when(repository.save(any(BuildReport.class)))
                .thenAnswer(call -> call.getArgument(0));
    }

    private static BuildReport sample() {
        return new BuildReport(UUID.randomUUID(), SUBMISSION_ID, "Анна",
                "ДЗ-1", true, "SUCCESS", "[OK] a", NOW);
    }
}

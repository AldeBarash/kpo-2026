package studying.gateway.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import studying.gateway.client.AnalysisClient;
import studying.gateway.client.StoreClient;
import studying.gateway.dto.AnalysisReport;
import studying.gateway.dto.AssignmentReports;
import studying.gateway.dto.StoredSubmission;
import studying.gateway.dto.SubmissionResult;
import studying.gateway.exception.ApplicationErrorCode;
import studying.gateway.exception.ApplicationException;

/** Тесты сценария сдачи: клиенты подменены, проверяем порядок и сбои. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Сценарий сдачи на шлюзе")
class SubmissionFlowServiceTest {
    private static final UUID ID =
            UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final byte[] BYTES = {1, 2, 3};
    private static final Instant NOW = Instant.parse("2026-11-29T12:00:00Z");
    private static final StoredSubmission STORED = new StoredSubmission(ID,
            "Анна", "HW-1", "a.zip", 3, NOW);
    private static final AnalysisReport REPORT = new AnalysisReport(ID,
            "Анна", "HW-1", true, "SUCCESS", List.of("[OK] a"), NOW);

    @Mock
    private StoreClient storeClient;

    @Mock
    private AnalysisClient analysisClient;

    private SubmissionFlowService service;

    @BeforeEach
    void setUp() {
        service = new SubmissionFlowService(storeClient, analysisClient);
    }

    @DisplayName("сдача: файл сохраняется, затем проверяется, ответ с обоими")
    @Test
    void submitsAndAnalyzes() {
        when(storeClient.save("Анна", "HW-1", "a.zip", BYTES))
                .thenReturn(STORED);
        when(analysisClient.analyze(ID, "Анна", "HW-1", BYTES))
                .thenReturn(REPORT);

        final SubmissionResult result = service.submit("Анна", "HW-1",
                "a.zip", BYTES);

        assertSame(STORED, result.submission());
        assertSame(REPORT, result.report());
    }

    @DisplayName("Store недоступен: ошибка 503, анализ не запускается")
    @Test
    void stopsWhenStoreIsDown() {
        when(storeClient.save("Анна", "HW-1", "a.zip", BYTES))
                .thenThrow(new ApplicationException(
                        ApplicationErrorCode.STORE_UNAVAILABLE, "Store down"));

        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.submit("Анна", "HW-1", "a.zip", BYTES));

        assertEquals(ApplicationErrorCode.STORE_UNAVAILABLE, ex.getCode());
        verifyNoInteractions(analysisClient);
    }

    @DisplayName("Analyze недоступен: в ошибке id сохранённой сдачи")
    @Test
    void reportsSavedIdWhenAnalysisIsDown() {
        when(storeClient.save("Анна", "HW-1", "a.zip", BYTES))
                .thenReturn(STORED);
        when(analysisClient.analyze(ID, "Анна", "HW-1", BYTES))
                .thenThrow(new ApplicationException(
                        ApplicationErrorCode.ANALYSIS_UNAVAILABLE, "down"));

        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.submit("Анна", "HW-1", "a.zip", BYTES));

        assertEquals(ApplicationErrorCode.ANALYSIS_UNAVAILABLE, ex.getCode());
        assertTrue(ex.getMessage().contains(ID.toString()));
        assertTrue(ex.getMessage().contains("/analyze"));
    }

    @DisplayName("другие ошибки Analyze проходят без изменений")
    @Test
    void keepsOtherAnalysisErrors() {
        when(storeClient.save("Анна", "HW-1", "a.zip", BYTES))
                .thenReturn(STORED);
        when(analysisClient.analyze(ID, "Анна", "HW-1", BYTES))
                .thenThrow(new ApplicationException(
                        ApplicationErrorCode.VALIDATION_ERROR, "плохо"));

        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.submit("Анна", "HW-1", "a.zip", BYTES));

        assertEquals(ApplicationErrorCode.VALIDATION_ERROR, ex.getCode());
        assertEquals("плохо", ex.getMessage());
    }

    @DisplayName("повторный анализ берёт файл из Store и проверяет заново")
    @Test
    void reanalyzesStoredSubmission() {
        when(storeClient.get(ID)).thenReturn(STORED);
        when(storeClient.download(ID)).thenReturn(BYTES);
        when(analysisClient.analyze(ID, "Анна", "HW-1", BYTES))
                .thenReturn(REPORT);

        final SubmissionResult result = service.reanalyze(ID);

        assertSame(STORED, result.submission());
        assertSame(REPORT, result.report());
    }

    @DisplayName("повторный анализ неизвестной сдачи: ошибка из Store")
    @Test
    void reanalysisOfUnknownSubmissionFails() {
        when(storeClient.get(ID)).thenThrow(new ApplicationException(
                ApplicationErrorCode.SUBMISSION_NOT_FOUND, "нет сдачи"));

        final ApplicationException ex = assertThrows(
                ApplicationException.class, () -> service.reanalyze(ID));

        assertEquals(ApplicationErrorCode.SUBMISSION_NOT_FOUND, ex.getCode());
        verifyNoInteractions(analysisClient);
    }

    @DisplayName("отчёт и сводка по заданию берутся из Analyze")
    @Test
    void delegatesReportQueries() {
        final AssignmentReports summary =
                new AssignmentReports("HW-1", 1, 1, 0, List.of(REPORT));
        when(analysisClient.getReport(ID)).thenReturn(REPORT);
        when(analysisClient.listByAssignment("HW-1")).thenReturn(summary);

        assertSame(REPORT, service.getReport(ID));
        assertSame(summary, service.listByAssignment("HW-1"));
    }
}

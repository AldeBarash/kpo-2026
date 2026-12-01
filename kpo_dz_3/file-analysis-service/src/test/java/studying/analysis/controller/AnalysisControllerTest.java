package studying.analysis.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import studying.analysis.entity.BuildReport;
import studying.analysis.exception.ApplicationErrorCode;
import studying.analysis.exception.ApplicationException;
import studying.analysis.service.AnalysisService;

/** Тесты HTTP-слоя: сервис подменён, ошибки идут через общий обработчик. */
@ExtendWith(MockitoExtension.class)
@DisplayName("REST API сервиса анализа")
class AnalysisControllerTest {
    private static final UUID SUBMISSION_ID = UUID.randomUUID();
    private static final BuildReport OK_REPORT =
            report(true, "SUCCESS", "[OK] a\n[OK] b");
    private static final BuildReport FAILED_REPORT =
            report(false, "FAILED", "[FAIL] a");

    @Mock
    private AnalysisService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new AnalysisController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @DisplayName("POST /analyses возвращает 201 и отчёт")
    @Test
    void createsReport() throws Exception {
        final byte[] bytes = {1, 2, 3};
        when(service.analyze(SUBMISSION_ID, "Анна", "HW-1", bytes))
                .thenReturn(OK_REPORT);

        mockMvc.perform(multipart("/analyses")
                        .file(new MockMultipartFile("file", "a.zip",
                                "application/zip", bytes))
                        .param("submissionId", SUBMISSION_ID.toString())
                        .param("studentName", "Анна")
                        .param("assignmentId", "HW-1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.submissionId")
                        .value(SUBMISSION_ID.toString()))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.details.length()").value(2));
    }

    @DisplayName("POST без файла возвращает 400 INVALID_REQUEST")
    @Test
    void rejectsMissingFile() throws Exception {
        mockMvc.perform(multipart("/analyses")
                        .param("submissionId", SUBMISSION_ID.toString())
                        .param("studentName", "Анна")
                        .param("assignmentId", "HW-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @DisplayName("POST с неверным submissionId возвращает VALIDATION_ERROR")
    @Test
    void rejectsBadSubmissionId() throws Exception {
        mockMvc.perform(multipart("/analyses")
                        .file(new MockMultipartFile("file", "a.zip",
                                "application/zip", new byte[] {1}))
                        .param("submissionId", "abc")
                        .param("studentName", "Анна")
                        .param("assignmentId", "HW-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @DisplayName("GET /reports/{id} возвращает отчёт")
    @Test
    void returnsReport() throws Exception {
        when(service.getBySubmission(SUBMISSION_ID)).thenReturn(FAILED_REPORT);

        mockMvc.perform(get("/reports/" + SUBMISSION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value("FAILED"));
    }

    @DisplayName("GET неизвестного отчёта возвращает 404 REPORT_NOT_FOUND")
    @Test
    void returnsNotFound() throws Exception {
        when(service.getBySubmission(SUBMISSION_ID))
                .thenThrow(new ApplicationException(
                        ApplicationErrorCode.REPORT_NOT_FOUND, "нет отчёта"));

        mockMvc.perform(get("/reports/" + SUBMISSION_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("REPORT_NOT_FOUND"));
    }

    @DisplayName("GET отчётов задания возвращает список и сводку")
    @Test
    void returnsAssignmentSummary() throws Exception {
        when(service.listByAssignment("HW-1"))
                .thenReturn(List.of(OK_REPORT, FAILED_REPORT));

        mockMvc.perform(get("/assignments/{id}/reports", "HW-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignmentId").value("HW-1"))
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.successful").value(1))
                .andExpect(jsonPath("$.failed").value(1))
                .andExpect(jsonPath("$.reports.length()").value(2));
    }

    @DisplayName("для задания без сдач возвращает нули и пустой список")
    @Test
    void returnsEmptySummary() throws Exception {
        when(service.listByAssignment("HW-2")).thenReturn(List.of());

        mockMvc.perform(get("/assignments/{id}/reports", "HW-2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.reports.length()").value(0));
    }

    @DisplayName("непредвиденная ошибка превращается в 500 INTERNAL_ERROR")
    @Test
    void hidesUnexpectedError() throws Exception {
        when(service.getBySubmission(SUBMISSION_ID))
                .thenThrow(new IllegalStateException("boom"));

        mockMvc.perform(get("/reports/" + SUBMISSION_ID))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"));
    }

    private static BuildReport report(final boolean success,
                                      final String status,
                                      final String details) {
        return new BuildReport(UUID.randomUUID(), SUBMISSION_ID, "Анна",
                "HW-1", success, status, details,
                Instant.parse("2026-11-29T12:00:00Z"));
    }
}

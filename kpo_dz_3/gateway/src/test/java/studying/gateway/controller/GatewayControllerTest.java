package studying.gateway.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import studying.gateway.dto.AnalysisReport;
import studying.gateway.dto.AssignmentReports;
import studying.gateway.dto.StoredSubmission;
import studying.gateway.dto.SubmissionResult;
import studying.gateway.exception.ApplicationErrorCode;
import studying.gateway.exception.ApplicationException;
import studying.gateway.service.SubmissionFlowService;

/** Тесты HTTP-слоя шлюза: сценарий подменён, ошибки идут через обработчик. */
@ExtendWith(MockitoExtension.class)
@DisplayName("REST API шлюза")
class GatewayControllerTest {
    private static final UUID ID = UUID.randomUUID();
    private static final Instant NOW = Instant.parse("2026-11-29T12:00:00Z");
    private static final StoredSubmission STORED = new StoredSubmission(ID,
            "Анна", "HW-1", "a.zip", 3, NOW);
    private static final AnalysisReport REPORT = new AnalysisReport(ID,
            "Анна", "HW-1", true, "SUCCESS", List.of("[OK] a"), NOW);

    @Mock
    private SubmissionFlowService flow;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new GatewayController(flow))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @DisplayName("POST /submissions возвращает 201 со сдачей и отчётом")
    @Test
    void createsSubmission() throws Exception {
        final byte[] bytes = {1, 2, 3};
        when(flow.submit("Анна", "HW-1", "a.zip", bytes))
                .thenReturn(new SubmissionResult(STORED, REPORT));

        mockMvc.perform(multipart("/submissions")
                        .file(new MockMultipartFile("file", "a.zip",
                                "application/zip", bytes))
                        .param("studentName", "Анна")
                        .param("assignmentId", "HW-1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.submission.id").value(ID.toString()))
                .andExpect(jsonPath("$.report.status").value("SUCCESS"));
    }

    @DisplayName("POST без файла возвращает 400 INVALID_REQUEST")
    @Test
    void rejectsMissingFile() throws Exception {
        mockMvc.perform(multipart("/submissions")
                        .param("studentName", "Анна")
                        .param("assignmentId", "HW-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @DisplayName("Store недоступен: 503 STORE_UNAVAILABLE")
    @Test
    void returns503WhenStoreIsDown() throws Exception {
        final byte[] bytes = {1};
        when(flow.submit("Анна", "HW-1", "a.zip", bytes))
                .thenThrow(new ApplicationException(
                        ApplicationErrorCode.STORE_UNAVAILABLE,
                        "Store недоступен"));

        mockMvc.perform(multipart("/submissions")
                        .file(new MockMultipartFile("file", "a.zip",
                                "application/zip", bytes))
                        .param("studentName", "Анна")
                        .param("assignmentId", "HW-1"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("STORE_UNAVAILABLE"))
                .andExpect(jsonPath("$.message").value("Store недоступен"));
    }

    @DisplayName("Analyze недоступен: 503 ANALYSIS_UNAVAILABLE")
    @Test
    void returns503WhenAnalysisIsDown() throws Exception {
        final byte[] bytes = {1};
        when(flow.submit("Анна", "HW-1", "a.zip", bytes))
                .thenThrow(new ApplicationException(
                        ApplicationErrorCode.ANALYSIS_UNAVAILABLE,
                        "сдача сохранена"));

        mockMvc.perform(multipart("/submissions")
                        .file(new MockMultipartFile("file", "a.zip",
                                "application/zip", bytes))
                        .param("studentName", "Анна")
                        .param("assignmentId", "HW-1"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("ANALYSIS_UNAVAILABLE"));
    }

    @DisplayName("POST /submissions/{id}/analyze запускает повторный анализ")
    @Test
    void reanalyzes() throws Exception {
        when(flow.reanalyze(ID))
                .thenReturn(new SubmissionResult(STORED, REPORT));

        mockMvc.perform(post("/submissions/" + ID + "/analyze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.report.success").value(true));
    }

    @DisplayName("GET /submissions/{id}/report возвращает отчёт")
    @Test
    void returnsReport() throws Exception {
        when(flow.getReport(ID)).thenReturn(REPORT);

        mockMvc.perform(get("/submissions/" + ID + "/report"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @DisplayName("GET отчёта неизвестной сдачи: 404 REPORT_NOT_FOUND")
    @Test
    void returnsNotFound() throws Exception {
        when(flow.getReport(ID)).thenThrow(new ApplicationException(
                ApplicationErrorCode.REPORT_NOT_FOUND, "нет отчёта"));

        mockMvc.perform(get("/submissions/" + ID + "/report"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("REPORT_NOT_FOUND"));
    }

    @DisplayName("GET /assignments/{id}/reports возвращает отчёты и сводку")
    @Test
    void returnsAssignmentReports() throws Exception {
        when(flow.listByAssignment("HW-1")).thenReturn(
                new AssignmentReports("HW-1", 1, 1, 0, List.of(REPORT)));

        mockMvc.perform(get("/assignments/{id}/reports", "HW-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.successful").value(1))
                .andExpect(jsonPath("$.reports.length()").value(1));
    }

    @DisplayName("неверный UUID возвращает 400 VALIDATION_ERROR")
    @Test
    void rejectsBadId() throws Exception {
        mockMvc.perform(get("/submissions/abc/report"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @DisplayName("непредвиденная ошибка превращается в 500 INTERNAL_ERROR")
    @Test
    void hidesUnexpectedError() throws Exception {
        when(flow.getReport(ID)).thenThrow(new IllegalStateException("boom"));

        mockMvc.perform(get("/submissions/" + ID + "/report"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"));
    }
}

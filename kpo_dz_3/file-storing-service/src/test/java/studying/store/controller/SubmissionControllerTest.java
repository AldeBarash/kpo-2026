package studying.store.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import studying.store.entity.Submission;
import studying.store.exception.ApplicationErrorCode;
import studying.store.exception.ApplicationException;
import studying.store.service.SubmissionService;

/** Тесты HTTP-слоя: сервис подменён, ошибки идут через общий обработчик. */
@ExtendWith(MockitoExtension.class)
@DisplayName("REST API хранилища сдач")
class SubmissionControllerTest {
    private static final UUID ID = UUID.randomUUID();
    private static final Submission SUBMISSION = new Submission(ID, "Анна",
            "ДЗ-1", "a.zip", 3, Instant.parse("2026-11-28T12:00:00Z"));

    @Mock
    private SubmissionService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new SubmissionController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @DisplayName("POST принимает файл и возвращает 201 с данными сдачи")
    @Test
    void createsSubmission() throws Exception {
        final byte[] bytes = {1, 2, 3};
        when(service.save("Анна", "ДЗ-1", "a.zip", bytes))
                .thenReturn(SUBMISSION);

        mockMvc.perform(multipart("/submissions")
                        .file(new MockMultipartFile("file", "a.zip",
                                "application/zip", bytes))
                        .param("studentName", "Анна")
                        .param("assignmentId", "ДЗ-1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ID.toString()))
                .andExpect(jsonPath("$.studentName").value("Анна"))
                .andExpect(jsonPath("$.sizeBytes").value(3));
    }

    @DisplayName("POST без файла возвращает 400 в едином формате ошибки")
    @Test
    void rejectsMissingFile() throws Exception {
        mockMvc.perform(multipart("/submissions")
                        .param("studentName", "Анна")
                        .param("assignmentId", "ДЗ-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @DisplayName("ошибка валидации из сервиса превращается в 400")
    @Test
    void mapsValidationError() throws Exception {
        final byte[] bytes = {1};
        when(service.save("", "ДЗ-1", "a.zip", bytes))
                .thenThrow(new ApplicationException(
                        ApplicationErrorCode.VALIDATION_ERROR, "нет имени"));

        mockMvc.perform(multipart("/submissions")
                        .file(new MockMultipartFile("file", "a.zip",
                                "application/zip", bytes))
                        .param("studentName", "")
                        .param("assignmentId", "ДЗ-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").value("нет имени"));
    }

    @DisplayName("GET возвращает данные сдачи")
    @Test
    void returnsSubmission() throws Exception {
        when(service.get(ID)).thenReturn(SUBMISSION);

        mockMvc.perform(get("/submissions/" + ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("a.zip"));
    }

    @DisplayName("GET неизвестной сдачи возвращает 404 SUBMISSION_NOT_FOUND")
    @Test
    void returnsNotFound() throws Exception {
        when(service.get(ID)).thenThrow(new ApplicationException(
                ApplicationErrorCode.SUBMISSION_NOT_FOUND, "нет такой сдачи"));

        mockMvc.perform(get("/submissions/" + ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("SUBMISSION_NOT_FOUND"));
    }

    @DisplayName("GET с некорректным UUID возвращает 400 VALIDATION_ERROR")
    @Test
    void rejectsBadId() throws Exception {
        mockMvc.perform(get("/submissions/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @DisplayName("GET файла отдаёт содержимое как вложение")
    @Test
    void downloadsFile() throws Exception {
        final byte[] bytes = {5, 6, 7};
        when(service.get(ID)).thenReturn(SUBMISSION);
        when(service.loadContent(SUBMISSION)).thenReturn(bytes);

        mockMvc.perform(get("/submissions/" + ID + "/file"))
                .andExpect(status().isOk())
                .andExpect(header().exists(HttpHeaders.CONTENT_DISPOSITION))
                .andExpect(content().bytes(bytes));
    }

    @DisplayName("непредвиденная ошибка превращается в 500 INTERNAL_ERROR")
    @Test
    void hidesUnexpectedError() throws Exception {
        when(service.get(ID)).thenThrow(new IllegalStateException("boom"));

        mockMvc.perform(get("/submissions/" + ID))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.message")
                        .value("Внутренняя ошибка сервиса"));
    }
}

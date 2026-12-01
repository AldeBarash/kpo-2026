package studying.analysis.controller;

import java.io.IOException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import studying.analysis.dto.AssignmentReportsResponse;
import studying.analysis.dto.ReportResponse;
import studying.analysis.entity.BuildReport;
import studying.analysis.exception.ApplicationErrorCode;
import studying.analysis.exception.ApplicationException;
import studying.analysis.service.AnalysisService;

/** REST API сервиса анализа. */
@RestController
@RequiredArgsConstructor
public class AnalysisController {
    private final AnalysisService service;

    /**
     * Проверяет файл сдачи и сохраняет отчёт.
     *
     * @param submissionId идентификатор сдачи
     * @param studentName имя студента
     * @param assignmentId идентификатор задания
     * @param file файл сдачи
     * @return созданный отчёт
     */
    @PostMapping(value = "/analyses",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReportResponse> analyze(
            @RequestParam("submissionId") final UUID submissionId,
            @RequestParam("studentName") final String studentName,
            @RequestParam("assignmentId") final String assignmentId,
            @RequestParam("file") final MultipartFile file) {
        final BuildReport report = service.analyze(submissionId,
                studentName, assignmentId, readBytes(file));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ReportResponse.from(report));
    }

    /**
     * Возвращает отчёт по сдаче.
     *
     * @param submissionId идентификатор сдачи
     * @return отчёт
     */
    @GetMapping("/reports/{submissionId}")
    public ReportResponse getReport(
            @PathVariable("submissionId") final UUID submissionId) {
        return ReportResponse.from(service.getBySubmission(submissionId));
    }

    /**
     * Возвращает отчёты по заданию и сводку для преподавателя.
     *
     * @param assignmentId идентификатор задания
     * @return отчёты и сводка
     */
    @GetMapping("/assignments/{assignmentId}/reports")
    public AssignmentReportsResponse listByAssignment(
            @PathVariable("assignmentId") final String assignmentId) {
        return AssignmentReportsResponse.from(assignmentId,
                service.listByAssignment(assignmentId));
    }

    private static byte[] readBytes(final MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new ApplicationException(
                    ApplicationErrorCode.INVALID_REQUEST,
                    "Не удалось прочитать загруженный файл", e);
        }
    }
}

package studying.gateway.controller;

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
import studying.gateway.dto.AnalysisReport;
import studying.gateway.dto.AssignmentReports;
import studying.gateway.dto.SubmissionResult;
import studying.gateway.exception.ApplicationErrorCode;
import studying.gateway.exception.ApplicationException;
import studying.gateway.service.SubmissionFlowService;

/** Единая точка входа для студентов и преподавателей. */
@RestController
@RequiredArgsConstructor
public class GatewayController {
    private static final String DEFAULT_FILE_NAME = "unnamed";

    private final SubmissionFlowService flow;

    /**
     * Принимает сдачу: сохраняет файл и сразу проверяет его.
     *
     * @param studentName имя студента
     * @param assignmentId идентификатор задания
     * @param file файл с исходниками
     * @return сдача и отчёт о сборке
     */
    @PostMapping(value = "/submissions",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SubmissionResult> submit(
            @RequestParam("studentName") final String studentName,
            @RequestParam("assignmentId") final String assignmentId,
            @RequestParam("file") final MultipartFile file) {
        final SubmissionResult result = flow.submit(studentName,
                assignmentId, fileName(file), readBytes(file));
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    /**
     * Повторно проверяет сохранённую сдачу, например после сбоя Analyze.
     *
     * @param id идентификатор сдачи
     * @return сдача и новый отчёт
     */
    @PostMapping("/submissions/{id}/analyze")
    public SubmissionResult reanalyze(@PathVariable("id") final UUID id) {
        return flow.reanalyze(id);
    }

    /**
     * Возвращает отчёт по сдаче.
     *
     * @param id идентификатор сдачи
     * @return отчёт
     */
    @GetMapping("/submissions/{id}/report")
    public AnalysisReport getReport(@PathVariable("id") final UUID id) {
        return flow.getReport(id);
    }

    /**
     * Возвращает отчёты по заданию и сводку для преподавателя.
     *
     * @param assignmentId идентификатор задания
     * @return отчёты и сводка
     */
    @GetMapping("/assignments/{assignmentId}/reports")
    public AssignmentReports listByAssignment(
            @PathVariable("assignmentId") final String assignmentId) {
        return flow.listByAssignment(assignmentId);
    }

    private static String fileName(final MultipartFile file) {
        final String name = file.getOriginalFilename();
        if (name == null || name.isBlank()) {
            return DEFAULT_FILE_NAME;
        }
        return name;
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

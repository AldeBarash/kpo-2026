package studying.gateway.client;

import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import studying.gateway.dto.AnalysisReport;
import studying.gateway.dto.AssignmentReports;
import studying.gateway.exception.ApplicationErrorCode;

/** Клиент File Analysis Service. */
public class AnalysisClient {
    private static final String FILE_NAME = "submission";

    private final RestClient restClient;
    private final RemoteCall call = new RemoteCall("File Analysis Service",
            ApplicationErrorCode.ANALYSIS_UNAVAILABLE);

    /**
     * Создаёт клиент.
     *
     * @param client настроенный HTTP-клиент с адресом сервиса
     */
    public AnalysisClient(final RestClient client) {
        this.restClient = client;
    }

    /**
     * Просит проверить файл и сохранить отчёт.
     *
     * @param submissionId идентификатор сдачи
     * @param studentName имя студента
     * @param assignmentId идентификатор задания
     * @param content байты файла
     * @return отчёт о сборке
     */
    public AnalysisReport analyze(final UUID submissionId,
                                  final String studentName,
                                  final String assignmentId,
                                  final byte[] content) {
        final MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("submissionId", submissionId.toString());
        body.add("studentName", studentName);
        body.add("assignmentId", assignmentId);
        body.add("file", new FileResource(content, FILE_NAME));
        return call.execute(() -> restClient.post()
                .uri("/analyses")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .body(AnalysisReport.class));
    }

    /**
     * Возвращает отчёт по сдаче.
     *
     * @param submissionId идентификатор сдачи
     * @return отчёт
     */
    public AnalysisReport getReport(final UUID submissionId) {
        return call.execute(() -> restClient.get()
                .uri("/reports/{id}", submissionId)
                .retrieve()
                .body(AnalysisReport.class));
    }

    /**
     * Возвращает отчёты по заданию и сводку.
     *
     * @param assignmentId идентификатор задания
     * @return отчёты и сводка
     */
    public AssignmentReports listByAssignment(final String assignmentId) {
        return call.execute(() -> restClient.get()
                .uri("/assignments/{id}/reports", assignmentId)
                .retrieve()
                .body(AssignmentReports.class));
    }
}

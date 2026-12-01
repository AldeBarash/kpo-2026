package studying.gateway.service;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import studying.gateway.client.AnalysisClient;
import studying.gateway.client.StoreClient;
import studying.gateway.dto.AnalysisReport;
import studying.gateway.dto.AssignmentReports;
import studying.gateway.dto.StoredSubmission;
import studying.gateway.dto.SubmissionResult;
import studying.gateway.exception.ApplicationErrorCode;
import studying.gateway.exception.ApplicationException;

/** Сценарий сдачи: сохранить файл в Store, затем проверить в Analyze. */
@Service
@RequiredArgsConstructor
public class SubmissionFlowService {
    private final StoreClient storeClient;
    private final AnalysisClient analysisClient;

    /**
     * Принимает сдачу: сохраняет файл и сразу проверяет его.
     * Если Store недоступен, ничего не сохранено и анализ не запускается.
     * Если недоступен Analyze, файл уже сохранён, и в ответе указан id
     * для повторного анализа.
     *
     * @param studentName имя студента
     * @param assignmentId идентификатор задания
     * @param fileName имя файла
     * @param content байты файла
     * @return сдача и отчёт
     */
    public SubmissionResult submit(final String studentName,
                                   final String assignmentId,
                                   final String fileName,
                                   final byte[] content) {
        final StoredSubmission stored = storeClient.save(studentName,
                assignmentId, fileName, content);
        try {
            return new SubmissionResult(stored, analyze(stored, content));
        } catch (ApplicationException e) {
            if (e.getCode() == ApplicationErrorCode.ANALYSIS_UNAVAILABLE) {
                throw new ApplicationException(
                        ApplicationErrorCode.ANALYSIS_UNAVAILABLE,
                        "Сдача сохранена (id=" + stored.id()
                                + "), но сервис анализа недоступен. "
                                + "Повторите анализ позже: POST /submissions/"
                                + stored.id() + "/analyze", e);
            }
            throw e;
        }
    }

    /**
     * Повторно проверяет уже сохранённую сдачу.
     *
     * @param id идентификатор сдачи
     * @return сдача и новый отчёт
     */
    public SubmissionResult reanalyze(final UUID id) {
        final StoredSubmission stored = storeClient.get(id);
        final byte[] content = storeClient.download(id);
        return new SubmissionResult(stored, analyze(stored, content));
    }

    /**
     * Возвращает отчёт по сдаче.
     *
     * @param id идентификатор сдачи
     * @return отчёт
     */
    public AnalysisReport getReport(final UUID id) {
        return analysisClient.getReport(id);
    }

    /**
     * Возвращает отчёты по заданию и сводку.
     *
     * @param assignmentId идентификатор задания
     * @return отчёты и сводка
     */
    public AssignmentReports listByAssignment(final String assignmentId) {
        return analysisClient.listByAssignment(assignmentId);
    }

    private AnalysisReport analyze(final StoredSubmission stored,
                                   final byte[] content) {
        return analysisClient.analyze(stored.id(), stored.studentName(),
                stored.assignmentId(), content);
    }
}

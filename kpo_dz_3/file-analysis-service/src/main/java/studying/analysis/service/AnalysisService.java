package studying.analysis.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import studying.analysis.check.BuildCheck;
import studying.analysis.check.CheckResult;
import studying.analysis.entity.BuildReport;
import studying.analysis.entity.BuildStatus;
import studying.analysis.exception.ApplicationErrorCode;
import studying.analysis.exception.ApplicationException;
import studying.analysis.repository.BuildReportRepository;

/** Запускает проверки сдачи и хранит отчёты о сборке. */
@Service
@RequiredArgsConstructor
public class AnalysisService {
    private static final int MAX_TEXT_LENGTH = 255;

    private final BuildReportRepository repository;
    private final List<BuildCheck> checks;
    private final Clock clock;

    /**
     * Проверяет файл и сохраняет отчёт. Повторный анализ той же сдачи
     * заменяет прежний отчёт.
     *
     * @param submissionId идентификатор сдачи
     * @param studentName имя студента
     * @param assignmentId идентификатор задания
     * @param content байты файла
     * @return сохранённый отчёт
     */
    public BuildReport analyze(final UUID submissionId,
                               final String studentName,
                               final String assignmentId,
                               final byte[] content) {
        requireText(studentName, "studentName");
        requireText(assignmentId, "assignmentId");

        final List<CheckResult> results = checks.stream()
                .map(check -> check.check(content))
                .toList();
        final boolean success = results.stream()
                .allMatch(CheckResult::passed);
        final UUID id = repository.findBySubmissionId(submissionId)
                .map(BuildReport::getId)
                .orElseGet(UUID::randomUUID);

        return repository.save(new BuildReport(id, submissionId,
                studentName.strip(), assignmentId.strip(), success,
                statusOf(success).name(), details(results),
                Instant.now(clock)));
    }

    /**
     * Возвращает отчёт по сдаче.
     *
     * @param submissionId идентификатор сдачи
     * @return отчёт
     */
    public BuildReport getBySubmission(final UUID submissionId) {
        return repository.findBySubmissionId(submissionId)
                .orElseThrow(() -> new ApplicationException(
                        ApplicationErrorCode.REPORT_NOT_FOUND,
                        "Отчёт по сдаче " + submissionId + " не найден"));
    }

    /**
     * Возвращает отчёты задания от старых к новым.
     *
     * @param assignmentId идентификатор задания
     * @return список отчётов, возможно пустой
     */
    public List<BuildReport> listByAssignment(final String assignmentId) {
        return repository.findByAssignmentIdOrderByAnalyzedAtAsc(
                assignmentId);
    }

    private static BuildStatus statusOf(final boolean success) {
        if (success) {
            return BuildStatus.SUCCESS;
        }
        return BuildStatus.FAILED;
    }

    private static String details(final List<CheckResult> results) {
        return results.stream()
                .map(AnalysisService::describe)
                .collect(Collectors.joining(BuildReport.DETAILS_SEPARATOR));
    }

    private static String describe(final CheckResult result) {
        if (result.passed()) {
            return "[OK] " + result.name() + ": " + result.message();
        }
        return "[FAIL] " + result.name() + ": " + result.message();
    }

    private static void requireText(final String value, final String field) {
        if (value == null || value.isBlank()) {
            throw new ApplicationException(
                    ApplicationErrorCode.VALIDATION_ERROR,
                    "Поле «" + field + "» не должно быть пустым");
        }
        if (value.length() > MAX_TEXT_LENGTH) {
            throw new ApplicationException(
                    ApplicationErrorCode.VALIDATION_ERROR,
                    "Поле «" + field + "» длиннее " + MAX_TEXT_LENGTH
                            + " символов");
        }
    }
}

package studying.store.dto;

import java.time.Instant;
import java.util.UUID;
import studying.store.entity.Submission;

/**
 * Данные о сдаче для клиента.
 *
 * @param id идентификатор сдачи
 * @param studentName имя студента
 * @param assignmentId идентификатор задания
 * @param fileName исходное имя файла
 * @param sizeBytes размер файла в байтах
 * @param submittedAt время сдачи
 */
public record SubmissionResponse(UUID id,
                                 String studentName,
                                 String assignmentId,
                                 String fileName,
                                 long sizeBytes,
                                 Instant submittedAt) {
    /**
     * Создаёт ответ по сохранённой сдаче.
     *
     * @param submission сдача
     * @return данные для клиента
     */
    public static SubmissionResponse from(final Submission submission) {
        return new SubmissionResponse(submission.getId(),
                submission.getStudentName(),
                submission.getAssignmentId(),
                submission.getFileName(),
                submission.getSizeBytes(),
                submission.getSubmittedAt());
    }
}

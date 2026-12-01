package studying.gateway.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Сдача, сохранённая в сервисе хранения.
 *
 * @param id идентификатор сдачи
 * @param studentName имя студента
 * @param assignmentId идентификатор задания
 * @param fileName исходное имя файла
 * @param sizeBytes размер файла в байтах
 * @param submittedAt время сдачи
 */
public record StoredSubmission(UUID id,
                               String studentName,
                               String assignmentId,
                               String fileName,
                               long sizeBytes,
                               Instant submittedAt) {
}

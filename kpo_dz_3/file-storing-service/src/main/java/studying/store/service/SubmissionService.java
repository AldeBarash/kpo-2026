package studying.store.service;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import studying.store.entity.Submission;
import studying.store.exception.ApplicationErrorCode;
import studying.store.exception.ApplicationException;
import studying.store.repository.SubmissionRepository;
import studying.store.storage.FileStorage;

/** Сценарии работы со сдачами: сохранить, получить, прочитать файл. */
@Service
@RequiredArgsConstructor
public class SubmissionService {
    private static final int MAX_TEXT_LENGTH = 255;
    private static final String DEFAULT_FILE_NAME = "unnamed";

    private final SubmissionRepository repository;
    private final FileStorage storage;
    private final Clock clock;

    /**
     * Сохраняет файл и запись о сдаче. Пустой файл допустим: его
     * отвергнет проверка на сборку, а не хранилище.
     *
     * @param studentName имя студента
     * @param assignmentId идентификатор задания
     * @param fileName исходное имя файла
     * @param content содержимое файла
     * @return сохранённая сдача
     */
    public Submission save(final String studentName,
                           final String assignmentId,
                           final String fileName,
                           final byte[] content) {
        final UUID id = UUID.randomUUID();
        final Submission submission = new Submission(id,
                requireText(studentName, "studentName"),
                requireText(assignmentId, "assignmentId"),
                normalizeFileName(fileName),
                content.length,
                Instant.now(clock));
        storage.save(id, content);
        try {
            return repository.save(submission);
        } catch (RuntimeException e) {
            storage.delete(id);
            throw e;
        }
    }

    /**
     * Возвращает сдачу по идентификатору.
     *
     * @param id идентификатор сдачи
     * @return сдача
     */
    public Submission get(final UUID id) {
        return repository.findById(id).orElseThrow(
                () -> new ApplicationException(
                        ApplicationErrorCode.SUBMISSION_NOT_FOUND,
                        "Сдача " + id + " не найдена"));
    }

    /**
     * Читает файл сдачи.
     *
     * @param submission сдача
     * @return содержимое файла
     */
    public byte[] loadContent(final Submission submission) {
        return storage.load(submission.getId());
    }

    private static String requireText(final String value,
                                      final String field) {
        if (value == null || value.isBlank()) {
            throw new ApplicationException(
                    ApplicationErrorCode.VALIDATION_ERROR,
                    "Поле «" + field + "» обязательно");
        }
        final String text = value.trim();
        if (text.length() > MAX_TEXT_LENGTH) {
            throw new ApplicationException(
                    ApplicationErrorCode.VALIDATION_ERROR,
                    "Поле «" + field + "» длиннее "
                            + MAX_TEXT_LENGTH + " символов");
        }
        return text;
    }

    private static String normalizeFileName(final String fileName) {
        String name = DEFAULT_FILE_NAME;
        if (fileName != null) {
            final int slash = Math.max(fileName.lastIndexOf('/'),
                    fileName.lastIndexOf('\\'));
            name = fileName.substring(slash + 1).trim();
        }
        if (name.isEmpty()) {
            name = DEFAULT_FILE_NAME;
        }
        if (name.length() > MAX_TEXT_LENGTH) {
            name = name.substring(0, MAX_TEXT_LENGTH);
        }
        return name;
    }
}

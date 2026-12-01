package studying.store.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import studying.store.entity.Submission;
import studying.store.exception.ApplicationErrorCode;
import studying.store.exception.ApplicationException;
import studying.store.repository.SubmissionRepository;
import studying.store.storage.FileStorage;

/** Тесты {@link SubmissionService}: репозиторий и файлы подменены. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Сервис сдач (SubmissionService)")
class SubmissionServiceTest {
    private static final Instant NOW = Instant.parse("2026-11-28T12:00:00Z");

    @Mock
    private SubmissionRepository repository;

    @Mock
    private FileStorage storage;

    private SubmissionService service;

    @BeforeEach
    void setUp() {
        service = new SubmissionService(repository, storage,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @DisplayName("сохраняет файл и запись о сдаче с временем из часов")
    @Test
    void savesFileAndMetadata() {
        final byte[] content = {1, 2, 3};
        when(repository.save(any(Submission.class)))
                .thenAnswer(call -> call.getArgument(0));

        final Submission saved = service.save("  Анна ", " ДЗ-3 ",
                "work.zip", content);

        assertEquals("Анна", saved.getStudentName());
        assertEquals("ДЗ-3", saved.getAssignmentId());
        assertEquals("work.zip", saved.getFileName());
        assertEquals(3, saved.getSizeBytes());
        assertEquals(NOW, saved.getSubmittedAt());
        verify(storage).save(saved.getId(), content);
    }

    @DisplayName("принимает пустой файл: его отвергнет проверка сборки")
    @Test
    void acceptsEmptyFile() {
        when(repository.save(any(Submission.class)))
                .thenAnswer(call -> call.getArgument(0));

        final Submission saved = service.save("Анна", "ДЗ-3", "a.zip",
                new byte[0]);

        assertEquals(0, saved.getSizeBytes());
    }

    @DisplayName("отвергает пустое имя студента с кодом VALIDATION_ERROR")
    @ParameterizedTest(name = "значение «{0}»")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsBlankStudentName(final String name) {
        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.save(name, "ДЗ-3", "a.zip", new byte[0]));

        assertEquals(ApplicationErrorCode.VALIDATION_ERROR, ex.getCode());
        verifyNoInteractions(storage, repository);
    }

    @DisplayName("отвергает пустой идентификатор задания")
    @ParameterizedTest(name = "значение «{0}»")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsBlankAssignment(final String assignment) {
        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.save("Анна", assignment, "a.zip",
                        new byte[0]));

        assertEquals(ApplicationErrorCode.VALIDATION_ERROR, ex.getCode());
    }

    @DisplayName("отвергает слишком длинное имя студента")
    @Test
    void rejectsTooLongName() {
        final String longName = "а".repeat(256);

        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.save(longName, "ДЗ-3", "a.zip", new byte[0]));

        assertEquals(ApplicationErrorCode.VALIDATION_ERROR, ex.getCode());
    }

    @DisplayName("оставляет в имени файла только последнюю часть пути")
    @ParameterizedTest(name = "{0} -> {1}")
    @ValueSource(strings = {"C:\\work\\a.zip", "dir/sub/a.zip", "a.zip"})
    void keepsOnlyFileName(final String original) {
        when(repository.save(any(Submission.class)))
                .thenAnswer(call -> call.getArgument(0));

        final Submission saved = service.save("Анна", "ДЗ-3", original,
                new byte[0]);

        assertEquals("a.zip", saved.getFileName());
    }

    @DisplayName("подставляет имя по умолчанию, если имени файла нет")
    @Test
    void usesDefaultFileName() {
        when(repository.save(any(Submission.class)))
                .thenAnswer(call -> call.getArgument(0));

        final Submission saved = service.save("Анна", "ДЗ-3", null,
                new byte[0]);

        assertEquals("unnamed", saved.getFileName());
    }

    @DisplayName("удаляет сохранённый файл, если запись в БД не удалась")
    @Test
    void removesFileWhenDatabaseFails() {
        when(repository.save(any(Submission.class)))
                .thenThrow(new IllegalStateException("db is down"));

        assertThrows(IllegalStateException.class,
                () -> service.save("Анна", "ДЗ-3", "a.zip", new byte[0]));

        verify(storage).delete(any(UUID.class));
    }

    @DisplayName("возвращает сдачу по идентификатору")
    @Test
    void returnsExistingSubmission() {
        final UUID id = UUID.randomUUID();
        final Submission submission = new Submission(id, "Анна", "ДЗ-3",
                "a.zip", 0, NOW);
        when(repository.findById(id)).thenReturn(Optional.of(submission));

        assertEquals(submission, service.get(id));
    }

    @DisplayName("бросает SUBMISSION_NOT_FOUND для неизвестной сдачи")
    @Test
    void failsForUnknownSubmission() {
        final UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        final ApplicationException ex = assertThrows(
                ApplicationException.class, () -> service.get(id));

        assertEquals(ApplicationErrorCode.SUBMISSION_NOT_FOUND, ex.getCode());
    }

    @DisplayName("читает содержимое файла через хранилище")
    @Test
    void loadsContentFromStorage() {
        final UUID id = UUID.randomUUID();
        final byte[] content = {9, 8, 7};
        final Submission submission = new Submission(id, "Анна", "ДЗ-3",
                "a.zip", 3, NOW);
        when(storage.load(id)).thenReturn(content);

        assertArrayEquals(content, service.loadContent(submission));
    }
}

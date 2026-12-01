package studying.store.storage;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import studying.store.exception.ApplicationErrorCode;
import studying.store.exception.ApplicationException;

/** Тесты {@link LocalFileStorage} на настоящей временной папке. */
@DisplayName("Файловое хранилище (LocalFileStorage)")
class LocalFileStorageTest {
    @DisplayName("сохраняет файл и читает его обратно")
    @Test
    void savesAndLoads(@TempDir final Path dir) {
        final LocalFileStorage storage =
                new LocalFileStorage(dir.resolve("files"));
        final UUID id = UUID.randomUUID();
        final byte[] content = {1, 2, 3};

        storage.save(id, content);

        assertArrayEquals(content, storage.load(id));
    }

    @DisplayName("чтение отсутствующего файла даёт FILE_STORAGE_ERROR")
    @Test
    void failsToLoadMissingFile(@TempDir final Path dir) {
        final LocalFileStorage storage = new LocalFileStorage(dir);

        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> storage.load(UUID.randomUUID()));

        assertEquals(ApplicationErrorCode.FILE_STORAGE_ERROR, ex.getCode());
    }

    @DisplayName("удаляет файл, а удаление отсутствующего файла безопасно")
    @Test
    void deletesFile(@TempDir final Path dir) {
        final LocalFileStorage storage = new LocalFileStorage(dir);
        final UUID id = UUID.randomUUID();
        storage.save(id, new byte[] {1});

        storage.delete(id);

        assertEquals(0, dir.toFile().list().length);
        assertDoesNotThrow(() -> storage.delete(id));
    }

    @DisplayName("папка занята файлом: сохранение даёт FILE_STORAGE_ERROR")
    @Test
    void failsWhenRootIsFile(@TempDir final Path dir) throws IOException {
        final Path blocked = Files.writeString(dir.resolve("blocked"), "x");
        final LocalFileStorage storage = new LocalFileStorage(blocked);

        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> storage.save(UUID.randomUUID(), new byte[] {1}));

        assertEquals(ApplicationErrorCode.FILE_STORAGE_ERROR, ex.getCode());
    }
}

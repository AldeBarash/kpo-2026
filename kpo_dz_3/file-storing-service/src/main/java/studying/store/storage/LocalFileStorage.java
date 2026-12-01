package studying.store.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import studying.store.exception.ApplicationErrorCode;
import studying.store.exception.ApplicationException;

/** Хранит файлы в папке на диске: имя файла равно идентификатору сдачи. */
@Slf4j
@Component
public final class LocalFileStorage implements FileStorage {
    private final Path root;

    /**
     * Создаёт хранилище в указанной папке.
     *
     * @param storageDir папка для файлов
     */
    public LocalFileStorage(
            @Value("${store.storage-dir}") final Path storageDir) {
        this.root = storageDir;
    }

    @Override
    public void save(final UUID id, final byte[] content) {
        try {
            Files.createDirectories(root);
            Files.write(root.resolve(id.toString()), content);
        } catch (IOException e) {
            throw new ApplicationException(
                    ApplicationErrorCode.FILE_STORAGE_ERROR,
                    "Не удалось сохранить файл сдачи " + id, e);
        }
    }

    @Override
    public byte[] load(final UUID id) {
        try {
            return Files.readAllBytes(root.resolve(id.toString()));
        } catch (IOException e) {
            throw new ApplicationException(
                    ApplicationErrorCode.FILE_STORAGE_ERROR,
                    "Файл сдачи " + id + " не найден или недоступен", e);
        }
    }

    @Override
    public void delete(final UUID id) {
        try {
            Files.deleteIfExists(root.resolve(id.toString()));
        } catch (IOException e) {
            log.warn("Не удалось удалить файл сдачи {}", id, e);
        }
    }
}

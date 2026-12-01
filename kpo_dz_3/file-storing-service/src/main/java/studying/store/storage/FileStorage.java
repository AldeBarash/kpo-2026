package studying.store.storage;

import java.util.UUID;

/** Хранилище содержимого файлов, адресуемых идентификатором сдачи. */
public interface FileStorage {
    /**
     * Сохраняет содержимое файла.
     *
     * @param id идентификатор сдачи
     * @param content содержимое файла
     */
    void save(UUID id, byte[] content);

    /**
     * Читает содержимое файла.
     *
     * @param id идентификатор сдачи
     * @return содержимое файла
     */
    byte[] load(UUID id);

    /**
     * Удаляет файл, если он есть.
     *
     * @param id идентификатор сдачи
     */
    void delete(UUID id);
}

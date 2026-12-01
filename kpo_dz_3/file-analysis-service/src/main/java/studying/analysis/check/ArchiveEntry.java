package studying.analysis.check;

/**
 * Файл внутри архива.
 *
 * @param name путь внутри архива, с прямыми слэшами
 * @param text текст файла для .java, для остальных файлов пустая строка
 */
public record ArchiveEntry(String name, String text) {
    /**
     * Возвращает имя файла без папок.
     *
     * @return последняя часть пути
     */
    public String fileName() {
        return name.substring(name.lastIndexOf('/') + 1);
    }
}

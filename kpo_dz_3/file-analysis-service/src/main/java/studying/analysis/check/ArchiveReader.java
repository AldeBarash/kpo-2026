package studying.analysis.check;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Читает список файлов ZIP-архива. */
public final class ArchiveReader {
    private static final int MAX_TEXT_BYTES = 1024 * 1024;
    private static final String JAVA_SUFFIX = ".java";

    private ArchiveReader() {
    }

    /**
     * Возвращает файлы архива. Текст читается только у .java файлов
     * (не больше 1 МБ на файл).
     *
     * @param content байты предполагаемого ZIP-архива
     * @return список файлов; пустой, если это не ZIP или архив повреждён
     */
    public static List<ArchiveEntry> entries(final byte[] content) {
        final List<ArchiveEntry> result = new ArrayList<>();
        try (ZipInputStream zip = new ZipInputStream(
                new ByteArrayInputStream(content))) {
            ZipEntry entry = zip.getNextEntry();
            while (entry != null) {
                final String name = entry.getName().replace('\\', '/');
                result.add(new ArchiveEntry(name, readText(zip, name)));
                entry = zip.getNextEntry();
            }
        } catch (IOException | IllegalArgumentException e) {
            return List.of();
        }
        return result;
    }

    private static String readText(final ZipInputStream zip,
                                   final String name) throws IOException {
        if (!name.endsWith(JAVA_SUFFIX)) {
            return "";
        }
        return new String(zip.readNBytes(MAX_TEXT_BYTES),
                StandardCharsets.UTF_8);
    }
}

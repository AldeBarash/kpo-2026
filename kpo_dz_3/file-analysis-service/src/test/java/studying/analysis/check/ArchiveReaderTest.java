package studying.analysis.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Тесты чтения архива. */
@DisplayName("Чтение ZIP-архива")
class ArchiveReaderTest {
    @DisplayName("возвращает файлы, текст читается только у .java")
    @Test
    void readsEntries() {
        final byte[] zip = Zips.zip("a/B.java", "class B { }",
                "a/readme.txt", "hello");

        final List<ArchiveEntry> entries = ArchiveReader.entries(zip);

        assertEquals(2, entries.size());
        assertEquals("a/B.java", entries.get(0).name());
        assertEquals("class B { }", entries.get(0).text());
        assertEquals("", entries.get(1).text());
    }

    @DisplayName("заменяет обратные слэши и находит имя без папок")
    @Test
    void normalizesPath() {
        final byte[] zip = Zips.zip("a\\b\\c.txt", "x");

        final ArchiveEntry entry = ArchiveReader.entries(zip).get(0);

        assertEquals("a/b/c.txt", entry.name());
        assertEquals("c.txt", entry.fileName());
    }

    @DisplayName("для обычного текста возвращает пустой список")
    @Test
    void returnsEmptyForNonZip() {
        final byte[] text = "не архив".getBytes(StandardCharsets.UTF_8);

        assertTrue(ArchiveReader.entries(text).isEmpty());
    }
}

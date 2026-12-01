package studying.analysis.check;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Тесты проверки «корректный ZIP». */
@DisplayName("Проверка: корректный ZIP-архив")
class ZipArchiveCheckTest {
    private final ZipArchiveCheck check = new ZipArchiveCheck();

    @DisplayName("принимает обычный архив")
    @Test
    void acceptsZip() {
        assertTrue(check.check(Zips.zip("a.txt", "hi")).passed());
    }

    @DisplayName("отклоняет обычный текстовый файл")
    @Test
    void rejectsPlainText() {
        final byte[] text = "просто текст".getBytes(StandardCharsets.UTF_8);

        assertFalse(check.check(text).passed());
    }

    @DisplayName("отклоняет пустой файл")
    @Test
    void rejectsEmpty() {
        assertFalse(check.check(new byte[0]).passed());
    }

    @DisplayName("отклоняет обрезанный архив")
    @Test
    void rejectsTruncated() {
        final byte[] zip = Zips.zip("a.txt", "hi");

        assertFalse(check.check(Arrays.copyOf(zip, 10)).passed());
    }
}

package studying.analysis.check;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Тесты проверки «файл не пустой». */
@DisplayName("Проверка: файл не пустой")
class NonEmptyFileCheckTest {
    private final NonEmptyFileCheck check = new NonEmptyFileCheck();

    @DisplayName("отклоняет пустой файл")
    @Test
    void rejectsEmpty() {
        assertFalse(check.check(new byte[0]).passed());
    }

    @DisplayName("принимает файл с содержимым")
    @Test
    void acceptsNonEmpty() {
        assertTrue(check.check(new byte[] {1}).passed());
    }
}

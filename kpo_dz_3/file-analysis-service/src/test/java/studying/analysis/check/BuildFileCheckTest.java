package studying.analysis.check;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Тесты проверки «есть файл сборки». */
@DisplayName("Проверка: есть файл сборки")
class BuildFileCheckTest {
    private final BuildFileCheck check = new BuildFileCheck();

    @DisplayName("находит build.gradle.kts в папке проекта")
    @Test
    void findsGradleInFolder() {
        final byte[] zip = Zips.zip("project/build.gradle.kts", "");

        assertTrue(check.check(zip).passed());
    }

    @DisplayName("находит pom.xml в корне")
    @Test
    void findsPom() {
        assertTrue(check.check(Zips.zip("pom.xml", "<project/>")).passed());
    }

    @DisplayName("отклоняет архив без файла сборки")
    @Test
    void rejectsWithoutBuildFile() {
        final byte[] zip = Zips.zip("src/Main.java", "class Main { }");

        assertFalse(check.check(zip).passed());
    }

    @DisplayName("отклоняет файл, который не архив")
    @Test
    void rejectsNonZip() {
        assertFalse(check.check(new byte[] {1, 2, 3}).passed());
    }
}

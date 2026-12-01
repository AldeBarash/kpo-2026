package studying.analysis.check;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Тесты проверки «исходники и метод main». */
@DisplayName("Проверка: исходники Java и метод main")
class MainMethodCheckTest {
    private static final String APP = "app/src/main/java/App.java";
    private final MainMethodCheck check = new MainMethodCheck();

    @DisplayName("принимает класс с обычным main")
    @Test
    void acceptsClassicMain() {
        final byte[] zip = Zips.zip(APP,
                "class App { public static void main(String[] a) { } }");

        assertTrue(check.check(zip).passed());
    }

    @DisplayName("принимает экземплярный main из Java 25")
    @Test
    void acceptsInstanceMain() {
        final byte[] zip = Zips.zip(APP, "class App { void main() { } }");

        assertTrue(check.check(zip).passed());
    }

    @DisplayName("отклоняет архив без .java в src/main/java")
    @Test
    void rejectsWithoutSources() {
        final byte[] zip = Zips.zip("README.md", "текст");

        assertFalse(check.check(zip).passed());
    }

    @DisplayName("отклоняет исходники без метода main")
    @Test
    void rejectsWithoutMain() {
        final byte[] zip = Zips.zip(APP, "class App { }");

        assertFalse(check.check(zip).passed());
    }

    @DisplayName("не засчитывает main, лежащий вне src/main/java")
    @Test
    void ignoresMainOutsideSources() {
        final byte[] zip = Zips.zip("src/test/java/T.java",
                "class T { void main() { } }");

        assertFalse(check.check(zip).passed());
    }
}

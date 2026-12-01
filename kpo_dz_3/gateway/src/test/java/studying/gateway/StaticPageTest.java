package studying.gateway;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

/** Проверяет, что страница отчётов упакована в шлюз. */
@DisplayName("Страница отчётов")
class StaticPageTest {
    @DisplayName("лежит в static и обращается к API сводки по заданию")
    @Test
    void pageIsPackagedAndUsesReportsApi() throws IOException {
        final ClassPathResource page =
                new ClassPathResource("static/index.html");

        assertTrue(page.exists());
        final String html = page.getContentAsString(StandardCharsets.UTF_8);
        assertTrue(html.contains("/assignments/"));
    }
}

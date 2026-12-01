package studying.analysis;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

/** Проверка, что приложение запускается вместе с миграциями. */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Приложение: сервис анализа")
class AnalysisApplicationTest {
    @DisplayName("контекст Spring поднимается вместе с миграциями базы")
    @Test
    void contextLoads(@Autowired final ApplicationContext context) {
        assertNotNull(context);
    }
}

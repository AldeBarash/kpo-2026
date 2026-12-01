package studying.analysis.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Проверяет, что Spring находит все правила в нужном порядке. */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Набор проверок в Spring")
class BuildChecksOrderTest {
    @DisplayName("все четыре проверки найдены и идут в заданном порядке")
    @Test
    void ordersChecks(@Autowired final List<BuildCheck> checks) {
        assertEquals(4, checks.size());
        assertInstanceOf(NonEmptyFileCheck.class, checks.get(0));
        assertInstanceOf(ZipArchiveCheck.class, checks.get(1));
        assertInstanceOf(BuildFileCheck.class, checks.get(2));
        assertInstanceOf(MainMethodCheck.class, checks.get(3));
    }
}

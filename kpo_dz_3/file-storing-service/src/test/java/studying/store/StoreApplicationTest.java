package studying.store;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import studying.store.entity.Submission;
import studying.store.service.SubmissionService;

/** Проверка всего сервиса целиком: H2 вместо PostgreSQL, временная папка. */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Приложение: File Storing Service")
class StoreApplicationTest {
    @DynamicPropertySource
    static void storageDir(final DynamicPropertyRegistry registry) {
        registry.add("store.storage-dir", StoreApplicationTest::newTempDir);
    }

    private static String newTempDir() {
        try {
            return Files.createTempDirectory("store-test").toString();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @DisplayName("контекст Spring успешно поднимается")
    @Test
    void contextLoads(@Autowired final ApplicationContext context) {
        assertNotNull(context);
    }

    @DisplayName("сданный файл и запись о сдаче читаются обратно")
    @Test
    void savesAndReadsBack(@Autowired final SubmissionService service) {
        final byte[] content = {4, 5, 6};

        final Submission saved = service.save("Анна", "ДЗ-1", "a.zip",
                content);
        final Submission found = service.get(saved.getId());

        assertEquals("Анна", found.getStudentName());
        assertEquals(3, found.getSizeBytes());
        assertArrayEquals(content, service.loadContent(found));
    }
}

package studying.analysis.check;

import java.util.Set;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Проверка 3: в архиве есть файл сборки Gradle или Maven. */
@Component
@Order(CheckOrder.BUILD_FILE)
public final class BuildFileCheck implements BuildCheck {
    private static final String NAME = "Есть файл сборки";
    private static final Set<String> BUILD_FILES =
            Set.of("build.gradle", "build.gradle.kts", "pom.xml");

    @Override
    public CheckResult check(final byte[] content) {
        final boolean found = ArchiveReader.entries(content).stream()
                .map(ArchiveEntry::fileName)
                .anyMatch(BUILD_FILES::contains);
        if (!found) {
            return CheckResult.fail(NAME,
                    "Не найден build.gradle, build.gradle.kts или pom.xml");
        }
        return CheckResult.ok(NAME, "Файл сборки найден");
    }
}

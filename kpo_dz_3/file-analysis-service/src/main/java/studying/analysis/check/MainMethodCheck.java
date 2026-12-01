package studying.analysis.check;

import java.util.List;
import java.util.regex.Pattern;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Проверка 4: в src/main/java есть .java файлы и метод main. */
@Component
@Order(CheckOrder.MAIN_METHOD)
public final class MainMethodCheck implements BuildCheck {
    private static final String NAME = "Есть исходники и метод main";
    private static final String SOURCE_DIR = "src/main/java/";
    private static final Pattern MAIN =
            Pattern.compile("\\bvoid\\s+main\\s*\\(");

    @Override
    public CheckResult check(final byte[] content) {
        final List<ArchiveEntry> sources = ArchiveReader.entries(content)
                .stream()
                .filter(MainMethodCheck::isMainSource)
                .toList();
        if (sources.isEmpty()) {
            return CheckResult.fail(NAME,
                    "В архиве нет .java файлов в src/main/java");
        }
        final boolean hasMain = sources.stream()
                .anyMatch(source -> MAIN.matcher(source.text()).find());
        if (!hasMain) {
            return CheckResult.fail(NAME,
                    "В исходниках не найден метод main");
        }
        return CheckResult.ok(NAME, "Исходников: " + sources.size()
                + ", метод main найден");
    }

    private static boolean isMainSource(final ArchiveEntry entry) {
        return entry.name().contains(SOURCE_DIR)
                && entry.name().endsWith(".java");
    }
}

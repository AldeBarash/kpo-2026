package studying.analysis.check;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Проверка 2: файл является корректным непустым ZIP-архивом. */
@Component
@Order(CheckOrder.ZIP)
public final class ZipArchiveCheck implements BuildCheck {
    private static final String NAME = "Файл является ZIP-архивом";

    @Override
    public CheckResult check(final byte[] content) {
        final int count = ArchiveReader.entries(content).size();
        if (count == 0) {
            return CheckResult.fail(NAME,
                    "Это не ZIP-архив, он повреждён или пуст");
        }
        return CheckResult.ok(NAME, "Файлов в архиве: " + count);
    }
}

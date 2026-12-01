package studying.analysis.check;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Проверка 1: файл не должен быть пустым (0 КБ). */
@Component
@Order(CheckOrder.NON_EMPTY)
public final class NonEmptyFileCheck implements BuildCheck {
    private static final String NAME = "Файл не пустой";

    @Override
    public CheckResult check(final byte[] content) {
        if (content.length == 0) {
            return CheckResult.fail(NAME, "Файл пустой (0 КБ)");
        }
        return CheckResult.ok(NAME,
                "Размер файла: " + content.length + " байт");
    }
}

package studying.analysis.check;

/**
 * Результат одной проверки.
 *
 * @param name название проверки
 * @param passed пройдена ли проверка
 * @param message пояснение для отчёта
 */
public record CheckResult(String name, boolean passed, String message) {
    /**
     * Создаёт результат успешной проверки.
     *
     * @param checkName название проверки
     * @param text пояснение
     * @return результат
     */
    public static CheckResult ok(final String checkName, final String text) {
        return new CheckResult(checkName, true, text);
    }

    /**
     * Создаёт результат проваленной проверки.
     *
     * @param checkName название проверки
     * @param text пояснение
     * @return результат
     */
    public static CheckResult fail(final String checkName,
                                   final String text) {
        return new CheckResult(checkName, false, text);
    }
}

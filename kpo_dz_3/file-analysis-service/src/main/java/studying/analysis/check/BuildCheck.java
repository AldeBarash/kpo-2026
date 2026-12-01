package studying.analysis.check;

/** Одна проверка сдачи. Новая проверка - это новый класс с этим методом. */
public interface BuildCheck {
    /**
     * Проверяет содержимое присланного файла.
     *
     * @param content байты файла
     * @return результат проверки
     */
    CheckResult check(byte[] content);
}

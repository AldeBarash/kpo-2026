package studying.analysis.check;

/** Порядок, в котором проверки попадают в отчёт. */
public final class CheckOrder {
    /** Файл не пустой. */
    public static final int NON_EMPTY = 1;
    /** Корректный ZIP. */
    public static final int ZIP = 2;
    /** Есть файл сборки. */
    public static final int BUILD_FILE = 3;
    /** Есть исходники и метод main. */
    public static final int MAIN_METHOD = 4;

    private CheckOrder() {
    }
}

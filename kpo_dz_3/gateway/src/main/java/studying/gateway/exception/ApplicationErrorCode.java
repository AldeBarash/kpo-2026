package studying.gateway.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Коды ошибок gateway и соответствующие им HTTP-статусы. */
@Getter
@RequiredArgsConstructor
public enum ApplicationErrorCode {
    /** Некорректные входные данные. */
    VALIDATION_ERROR(400),
    /** Некорректный запрос. */
    INVALID_REQUEST(400),
    /** Сдача не найдена. */
    SUBMISSION_NOT_FOUND(404),
    /** Отчёт не найден. */
    REPORT_NOT_FOUND(404),
    /** Файл слишком большой. */
    FILE_TOO_LARGE(413),
    /** Непредвиденная ошибка. */
    INTERNAL_ERROR(500),
    /** Сервис хранения файлов недоступен. */
    STORE_UNAVAILABLE(503),
    /** Сервис анализа недоступен. */
    ANALYSIS_UNAVAILABLE(503);

    private final int httpStatus;

    /**
     * Находит код по имени, которое прислал другой сервис.
     *
     * @param name имя кода, например SUBMISSION_NOT_FOUND
     * @return код или INVALID_REQUEST, если такого кода нет
     */
    public static ApplicationErrorCode fromName(final String name) {
        for (final ApplicationErrorCode code : values()) {
            if (code.name().equals(name)) {
                return code;
            }
        }
        return INVALID_REQUEST;
    }
}

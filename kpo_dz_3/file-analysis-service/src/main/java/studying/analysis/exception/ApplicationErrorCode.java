package studying.analysis.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Коды ошибок сервиса анализа и соответствующие им HTTP-статусы. */
@Getter
@RequiredArgsConstructor
public enum ApplicationErrorCode {
    /** Некорректные входные данные. */
    VALIDATION_ERROR(400),
    /** Некорректный запрос. */
    INVALID_REQUEST(400),
    /** Отчёт не найден. */
    REPORT_NOT_FOUND(404),
    /** Файл слишком большой. */
    FILE_TOO_LARGE(413),
    /** Непредвиденная ошибка. */
    INTERNAL_ERROR(500);

    private final int httpStatus;
}

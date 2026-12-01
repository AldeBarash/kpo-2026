package studying.analysis.exception;

import lombok.Getter;

/** Ошибка приложения с кодом, по которому выбирается HTTP-статус. */
@Getter
public final class ApplicationException extends RuntimeException {
    private final ApplicationErrorCode code;

    /**
     * Создаёт ошибку.
     *
     * @param errorCode код ошибки
     * @param message понятное описание
     */
    public ApplicationException(final ApplicationErrorCode errorCode,
                                final String message) {
        super(message);
        this.code = errorCode;
    }

    /**
     * Создаёт ошибку с причиной.
     *
     * @param errorCode код ошибки
     * @param message понятное описание
     * @param cause исходная причина
     */
    public ApplicationException(final ApplicationErrorCode errorCode,
                                final String message,
                                final Throwable cause) {
        super(message, cause);
        this.code = errorCode;
    }
}

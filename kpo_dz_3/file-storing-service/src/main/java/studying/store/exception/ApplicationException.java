package studying.store.exception;

import lombok.Getter;

/** Ошибка приложения: код для клиента и понятное описание. */
@Getter
public final class ApplicationException extends RuntimeException {
    private final ApplicationErrorCode code;

    /**
     * Создаёт ошибку приложения.
     *
     * @param errorCode код ошибки
     * @param message описание ошибки
     */
    public ApplicationException(final ApplicationErrorCode errorCode,
                                final String message) {
        super(message);
        this.code = errorCode;
    }

    /**
     * Создаёт ошибку приложения с причиной.
     *
     * @param errorCode код ошибки
     * @param message описание ошибки
     * @param cause исходная причина
     */
    public ApplicationException(final ApplicationErrorCode errorCode,
                                final String message,
                                final Throwable cause) {
        super(message, cause);
        this.code = errorCode;
    }
}

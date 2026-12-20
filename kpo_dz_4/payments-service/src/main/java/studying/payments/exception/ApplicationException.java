package studying.payments.exception;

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
}

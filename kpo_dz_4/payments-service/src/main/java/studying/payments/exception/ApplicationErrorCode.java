package studying.payments.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Коды ошибок Payments Service и соответствующие HTTP-статусы. */
@Getter
@RequiredArgsConstructor
public enum ApplicationErrorCode {
    VALIDATION_ERROR(400),
    INVALID_REQUEST(400),
    ACCOUNT_NOT_FOUND(404),
    ACCOUNT_ALREADY_EXISTS(409),
    INTERNAL_ERROR(500);

    private final int httpStatus;
}

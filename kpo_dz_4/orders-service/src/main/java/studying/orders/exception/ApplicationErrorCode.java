package studying.orders.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Коды ошибок Orders Service и соответствующие HTTP-статусы. */
@Getter
@RequiredArgsConstructor
public enum ApplicationErrorCode {
    VALIDATION_ERROR(400),
    INVALID_REQUEST(400),
    ORDER_NOT_FOUND(404),
    INTERNAL_ERROR(500);

    private final int httpStatus;
}

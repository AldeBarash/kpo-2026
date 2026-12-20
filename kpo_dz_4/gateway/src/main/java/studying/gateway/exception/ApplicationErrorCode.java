package studying.gateway.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Коды ошибок Gateway и соответствующие HTTP-статусы. */
@Getter
@RequiredArgsConstructor
public enum ApplicationErrorCode {
    INVALID_REQUEST(400),
    INTERNAL_ERROR(500),
    SERVICE_UNAVAILABLE(503);

    private final int httpStatus;
}

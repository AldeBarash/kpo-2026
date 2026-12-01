package studying.store.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Коды ошибок File Storing Service и соответствующие HTTP-статусы. */
@Getter
@RequiredArgsConstructor
public enum ApplicationErrorCode {
    VALIDATION_ERROR(400),
    INVALID_REQUEST(400),
    SUBMISSION_NOT_FOUND(404),
    FILE_TOO_LARGE(413),
    FILE_STORAGE_ERROR(500),
    INTERNAL_ERROR(500);

    private final int httpStatus;
}

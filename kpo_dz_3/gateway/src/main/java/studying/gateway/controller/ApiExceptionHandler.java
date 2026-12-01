package studying.gateway.controller;

import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import studying.gateway.dto.ApiError;
import studying.gateway.exception.ApplicationErrorCode;
import studying.gateway.exception.ApplicationException;

/** Превращает любые ошибки в единый JSON-ответ вместо пустого 500. */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    /**
     * Обрабатывает ошибки приложения, в том числе недоступность сервисов.
     *
     * @param ex ошибка
     * @return ответ с кодом и описанием
     */
    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ApiError> handleApplication(
            final ApplicationException ex) {
        return build(ex.getCode(), ex.getMessage());
    }

    /**
     * Обрабатывает некорректное значение параметра.
     *
     * @param ex ошибка
     * @return ответ с кодом VALIDATION_ERROR
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(
            final MethodArgumentTypeMismatchException ex) {
        return build(ApplicationErrorCode.VALIDATION_ERROR,
                "Некорректное значение параметра «" + ex.getName() + "»");
    }

    /**
     * Обрабатывает остальные ошибки: ошибки запроса Spring и сбои.
     *
     * @param ex ошибка
     * @return ответ с кодом и описанием
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(final Exception ex) {
        if (ex instanceof MaxUploadSizeExceededException) {
            return build(ApplicationErrorCode.FILE_TOO_LARGE,
                    "Файл слишком большой");
        }
        if (ex instanceof ErrorResponse requestError) {
            return ResponseEntity.status(requestError.getStatusCode())
                    .body(new ApiError(
                            ApplicationErrorCode.INVALID_REQUEST.name(),
                            requestError.getBody().getDetail(),
                            Instant.now()));
        }
        log.error("Непредвиденная ошибка", ex);
        return build(ApplicationErrorCode.INTERNAL_ERROR,
                "Внутренняя ошибка сервиса");
    }

    private static ResponseEntity<ApiError> build(
            final ApplicationErrorCode code, final String message) {
        return ResponseEntity.status(code.getHttpStatus())
                .body(new ApiError(code.name(), message, Instant.now()));
    }
}

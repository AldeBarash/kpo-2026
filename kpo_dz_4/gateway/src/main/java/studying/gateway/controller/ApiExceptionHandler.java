package studying.gateway.controller;

import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import studying.gateway.dto.ApiError;
import studying.gateway.exception.ApplicationErrorCode;
import studying.gateway.exception.ApplicationException;

/** Превращает любые ошибки Gateway в единый JSON-ответ. */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    /**
     * Обрабатывает ошибки приложения (например, сервис недоступен).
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
     * Обрабатывает остальные ошибки: ошибки запроса Spring и сбои.
     *
     * @param ex ошибка
     * @return ответ с кодом и описанием
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(final Exception ex) {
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

package studying.payments.controller;

import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import studying.payments.dto.ApiError;
import studying.payments.exception.ApplicationErrorCode;
import studying.payments.exception.ApplicationException;

/** Превращает любые ошибки в единый JSON-ответ вместо пустого 500. */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    /**
     * Обрабатывает ошибки приложения.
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
     * Обрабатывает некорректное значение заголовка или параметра.
     *
     * @param ex ошибка
     * @return ответ с кодом VALIDATION_ERROR
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(
            final MethodArgumentTypeMismatchException ex) {
        return build(ApplicationErrorCode.VALIDATION_ERROR,
                "Некорректное значение «" + ex.getName() + "»");
    }

    /**
     * Обрабатывает тело запроса, которое нельзя прочитать как JSON.
     *
     * @param ex ошибка
     * @return ответ с кодом INVALID_REQUEST
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(
            final HttpMessageNotReadableException ex) {
        return build(ApplicationErrorCode.INVALID_REQUEST,
                "Некорректное тело запроса");
    }

    /**
     * Обрабатывает одновременное создание одного и того же счёта.
     *
     * @param ex ошибка
     * @return ответ с кодом ACCOUNT_ALREADY_EXISTS
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleConflict(
            final DataIntegrityViolationException ex) {
        return build(ApplicationErrorCode.ACCOUNT_ALREADY_EXISTS,
                "Счёт уже существует");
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

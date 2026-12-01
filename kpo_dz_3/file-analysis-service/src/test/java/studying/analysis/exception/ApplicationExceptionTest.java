package studying.analysis.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Тесты кастомной ошибки приложения. */
@DisplayName("ApplicationException")
class ApplicationExceptionTest {
    @DisplayName("хранит код ошибки и сообщение")
    @Test
    void keepsCodeAndMessage() {
        final ApplicationException ex = new ApplicationException(
                ApplicationErrorCode.REPORT_NOT_FOUND, "нет отчёта");

        assertEquals(ApplicationErrorCode.REPORT_NOT_FOUND, ex.getCode());
        assertEquals("нет отчёта", ex.getMessage());
    }

    @DisplayName("хранит исходную причину ошибки")
    @Test
    void keepsCause() {
        final IllegalStateException cause = new IllegalStateException("boom");

        final ApplicationException ex = new ApplicationException(
                ApplicationErrorCode.INTERNAL_ERROR, "сбой", cause);

        assertSame(cause, ex.getCause());
    }

    @DisplayName("HTTP-статус соответствует коду ошибки")
    @Test
    void mapsHttpStatus() {
        final ApplicationErrorCode notFound =
                ApplicationErrorCode.REPORT_NOT_FOUND;
        final ApplicationErrorCode invalid =
                ApplicationErrorCode.VALIDATION_ERROR;

        assertEquals(404, notFound.getHttpStatus());
        assertEquals(400, invalid.getHttpStatus());
    }
}

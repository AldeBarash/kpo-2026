package studying.gateway.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Тесты кодов ошибок шлюза. */
@DisplayName("Коды ошибок шлюза")
class ApplicationErrorCodeTest {
    @DisplayName("находит код по имени из ответа другого сервиса")
    @Test
    void findsKnownCode() {
        assertEquals(ApplicationErrorCode.REPORT_NOT_FOUND,
                ApplicationErrorCode.fromName("REPORT_NOT_FOUND"));
    }

    @DisplayName("для неизвестного имени возвращает INVALID_REQUEST")
    @Test
    void fallsBackForUnknownCode() {
        assertEquals(ApplicationErrorCode.INVALID_REQUEST,
                ApplicationErrorCode.fromName("WHAT"));
        assertEquals(ApplicationErrorCode.INVALID_REQUEST,
                ApplicationErrorCode.fromName(null));
    }

    @DisplayName("сервисы недоступны со статусом 503")
    @Test
    void unavailableCodesAre503() {
        final int expected = 503;

        assertEquals(expected,
                ApplicationErrorCode.STORE_UNAVAILABLE.getHttpStatus());
        assertEquals(expected,
                ApplicationErrorCode.ANALYSIS_UNAVAILABLE.getHttpStatus());
    }
}

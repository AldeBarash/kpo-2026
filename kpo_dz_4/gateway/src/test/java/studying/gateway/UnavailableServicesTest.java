package studying.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import studying.gateway.exception.ApplicationErrorCode;
import studying.gateway.exception.ApplicationException;
import studying.gateway.service.RoutingService;

/** Gateway по-настоящему не может достучаться до сервисов (порт закрыт). */
@SpringBootTest(properties = {
        "gateway.payments-url=http://localhost:1",
        "gateway.orders-url=http://localhost:1"})
@DisplayName("Gateway: сервисы недоступны")
class UnavailableServicesTest {
    @DisplayName("обращение к закрытому порту даёт SERVICE_UNAVAILABLE")
    @Test
    void reportsUnavailable(@Autowired final RoutingService routing) {
        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> routing.forward(HttpMethod.GET, "/orders", null, "1",
                        null, new byte[0]));
        assertEquals(ApplicationErrorCode.SERVICE_UNAVAILABLE, ex.getCode());
    }
}

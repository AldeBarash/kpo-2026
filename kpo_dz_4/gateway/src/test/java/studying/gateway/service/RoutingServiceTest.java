package studying.gateway.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import studying.gateway.exception.ApplicationErrorCode;
import studying.gateway.exception.ApplicationException;

/** Тесты {@link RoutingService}: сервисы имитирует MockRestServiceServer. */
@DisplayName("Маршрутизация (RoutingService)")
class RoutingServiceTest {
    private static final String PAYMENTS = "http://payments:8083";
    private static final String ORDERS = "http://orders:8084";

    private MockRestServiceServer server;
    private RoutingService routing;

    @BeforeEach
    void setUp() {
        final RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        routing = new RoutingService(builder.build(), PAYMENTS, ORDERS);
    }

    @DisplayName("запрос заказов уходит в Orders с заголовком и параметрами")
    @Test
    void routesOrdersToOrdersService() {
        server.expect(requestTo(ORDERS + "/orders?page=1"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("X-User-Id", "1"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        final ResponseEntity<byte[]> response = routing.forward(
                HttpMethod.GET, "/orders", "page=1", "1", null, new byte[0]);
        assertEquals(200, response.getStatusCode().value());
        assertEquals("[]", text(response));
        server.verify();
    }

    @DisplayName("запрос к счетам уходит в Payments вместе с телом")
    @Test
    void routesAccountsToPaymentsService() {
        server.expect(requestTo(PAYMENTS + "/accounts/deposit"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-User-Id", "2"))
                .andExpect(header("Content-Type", "application/json"))
                .andExpect(content().string("{\"amount\":5}"))
                .andRespond(withSuccess("{\"balance\":5}",
                        MediaType.APPLICATION_JSON));
        final ResponseEntity<byte[]> response = routing.forward(
                HttpMethod.POST, "/accounts/deposit", null, "2",
                "application/json",
                "{\"amount\":5}".getBytes(StandardCharsets.UTF_8));
        assertEquals(200, response.getStatusCode().value());
        assertEquals("{\"balance\":5}", text(response));
        server.verify();
    }

    @DisplayName("ошибка самого сервиса (404) передаётся клиенту как есть")
    @Test
    void passesServiceErrorThrough() {
        server.expect(requestTo(ORDERS + "/orders/x"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"code\":\"ORDER_NOT_FOUND\"}"));
        final ResponseEntity<byte[]> response = routing.forward(
                HttpMethod.GET, "/orders/x", null, "1", null, new byte[0]);
        assertEquals(404, response.getStatusCode().value());
        assertEquals("{\"code\":\"ORDER_NOT_FOUND\"}", text(response));
    }

    @DisplayName("если сервис недоступен, возвращается SERVICE_UNAVAILABLE")
    @Test
    void reportsUnavailableService() {
        server.expect(requestTo(PAYMENTS + "/accounts/balance"))
                .andRespond(request -> {
                    throw new IOException("connection refused");
                });

        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> routing.forward(HttpMethod.GET, "/accounts/balance",
                        null, "1", null, new byte[0]));
        assertEquals(ApplicationErrorCode.SERVICE_UNAVAILABLE, ex.getCode());
    }

    private static String text(final ResponseEntity<byte[]> response) {
        return new String(response.getBody(), StandardCharsets.UTF_8);
    }
}

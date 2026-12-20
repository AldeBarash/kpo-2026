package studying.gateway.service;

import java.net.URI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import studying.gateway.exception.ApplicationErrorCode;
import studying.gateway.exception.ApplicationException;

/** Пересылает запрос в Payments (/accounts) или в Orders (остальное). */
@Slf4j
@Service
public class RoutingService {
    private static final String ACCOUNTS_PREFIX = "/accounts";
    private static final String USER_HEADER = "X-User-Id";

    private final RestClient client;
    private final String paymentsUrl;
    private final String ordersUrl;

    /**
     * Создаёт сервис маршрутизации.
     *
     * @param httpClient клиент для обращений в сервисы
     * @param payments адрес Payments Service
     * @param orders адрес Orders Service
     */
    public RoutingService(final RestClient httpClient,
                          @Value("${gateway.payments-url}")
                          final String payments,
                          @Value("${gateway.orders-url}")
                          final String orders) {
        this.client = httpClient;
        this.paymentsUrl = payments;
        this.ordersUrl = orders;
    }

    /**
     * Пересылает запрос и возвращает ответ сервиса как есть
     * (включая коды ошибок 4xx и 5xx самого сервиса).
     *
     * @param method HTTP-метод
     * @param path путь запроса
     * @param query строка параметров или null
     * @param userId значение заголовка X-User-Id или null
     * @param contentType тип содержимого или null
     * @param body тело запроса
     * @return ответ сервиса
     */
    public ResponseEntity<byte[]> forward(final HttpMethod method,
                final String path, final String query, final String userId,
                final String contentType, final byte[] body) {
        final boolean toPayments = path.startsWith(ACCOUNTS_PREFIX);
        final URI uri = UriComponentsBuilder
                .fromUriString(baseUrl(toPayments) + path)
                .query(query).build(true).toUri();
        final RestClient.RequestBodySpec request =
                client.method(method).uri(uri);
        if (userId != null) {
            request.header(USER_HEADER, userId);
        }
        if (contentType != null) {
            request.header(HttpHeaders.CONTENT_TYPE, contentType);
        }
        if (body != null && body.length > 0) {
            request.body(body);
        }
        try {
            return request.exchange((req, response) -> ResponseEntity
                    .status(response.getStatusCode())
                    .contentType(response.getHeaders().getContentType())
                    .body(response.bodyTo(byte[].class)));
        } catch (ResourceAccessException e) {
            log.warn("Сервис {} недоступен: {}", serviceName(toPayments),
                    e.getMessage());
            throw new ApplicationException(
                    ApplicationErrorCode.SERVICE_UNAVAILABLE,
                    "Сервис " + serviceName(toPayments)
                            + " временно недоступен, попробуйте позже");
        }
    }

    private String baseUrl(final boolean toPayments) {
        if (toPayments) {
            return paymentsUrl;
        }
        return ordersUrl;
    }

    private static String serviceName(final boolean toPayments) {
        if (toPayments) {
            return "payments-service";
        }
        return "orders-service";
    }
}

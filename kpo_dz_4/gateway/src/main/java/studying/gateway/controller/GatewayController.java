package studying.gateway.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import studying.gateway.service.RoutingService;

/** Единая точка входа: пересылает запросы в Payments и Orders. */
@RestController
@RequiredArgsConstructor
public class GatewayController {
    private static final String USER_HEADER = "X-User-Id";

    private final RoutingService routing;

    /**
     * Принимает запрос к счетам или заказам и пересылает его.
     *
     * @param request исходный запрос
     * @return ответ сервиса
     * @throws IOException если не удалось прочитать тело запроса
     */
    @RequestMapping({"/accounts", "/accounts/**", "/orders", "/orders/**"})
    public ResponseEntity<byte[]> route(final HttpServletRequest request)
            throws IOException {
        return routing.forward(HttpMethod.valueOf(request.getMethod()),
                request.getRequestURI(), request.getQueryString(),
                request.getHeader(USER_HEADER), request.getContentType(),
                request.getInputStream().readAllBytes());
    }
}

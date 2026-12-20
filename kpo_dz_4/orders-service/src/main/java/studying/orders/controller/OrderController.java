package studying.orders.controller;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import studying.orders.dto.CreateOrderRequest;
import studying.orders.dto.OrderResponse;
import studying.orders.service.OrderService;

/** REST API заказов. Пользователь определяется заголовком X-User-Id. */
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    /** Заголовок с идентификатором пользователя. */
    public static final String USER_HEADER = "X-User-Id";

    private final OrderService service;

    /**
     * Создаёт заказ; оплата запускается асинхронно.
     *
     * @param userId идентификатор пользователя
     * @param request сумма и описание
     * @return созданный заказ со статусом NEW
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(
            @RequestHeader(USER_HEADER) final long userId,
            @RequestBody final CreateOrderRequest request) {
        return OrderResponse.of(service.create(userId, request.amount(),
                request.description()));
    }

    /**
     * Показывает список заказов пользователя.
     *
     * @param userId идентификатор пользователя
     * @return заказы, новые сверху
     */
    @GetMapping
    public List<OrderResponse> list(
            @RequestHeader(USER_HEADER) final long userId) {
        return service.list(userId).stream().map(OrderResponse::of).toList();
    }

    /**
     * Показывает один заказ, в том числе его статус.
     *
     * @param userId идентификатор пользователя
     * @param id идентификатор заказа
     * @return заказ
     */
    @GetMapping("/{id}")
    public OrderResponse get(@RequestHeader(USER_HEADER) final long userId,
                             @PathVariable final UUID id) {
        return OrderResponse.of(service.get(userId, id));
    }
}

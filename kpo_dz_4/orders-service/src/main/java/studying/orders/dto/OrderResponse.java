package studying.orders.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import studying.orders.entity.OrderStatus;
import studying.orders.entity.ShopOrder;

/**
 * Заказ в ответе API.
 *
 * @param id идентификатор заказа
 * @param userId идентификатор пользователя
 * @param amount сумма заказа
 * @param description описание заказа
 * @param status статус заказа
 * @param createdAt время создания
 */
public record OrderResponse(UUID id, long userId, BigDecimal amount,
                            String description, OrderStatus status,
                            Instant createdAt) {
    /**
     * Строит ответ по заказу.
     *
     * @param order заказ
     * @return ответ API
     */
    public static OrderResponse of(final ShopOrder order) {
        return new OrderResponse(order.getId(), order.getUserId(),
                order.getAmount(), order.getDescription(),
                order.getStatus(), order.getCreatedAt());
    }
}

package studying.orders.dto;

import java.math.BigDecimal;

/**
 * Запрос на создание заказа.
 *
 * @param amount сумма заказа
 * @param description описание заказа
 */
public record CreateOrderRequest(BigDecimal amount, String description) {
}

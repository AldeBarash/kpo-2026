package studying.orders.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Сообщение «оплатить заказ» для Payments Service.
 *
 * @param orderId идентификатор заказа
 * @param userId идентификатор пользователя
 * @param amount сумма к списанию
 */
public record PaymentRequest(UUID orderId, long userId, BigDecimal amount) {
}

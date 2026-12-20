package studying.payments.dto;

import java.util.UUID;

/**
 * Результат оплаты, который уходит в Orders Service.
 *
 * @param orderId идентификатор заказа
 * @param success true, если деньги списаны
 * @param reason OK, ACCOUNT_NOT_FOUND или INSUFFICIENT_FUNDS
 */
public record PaymentResult(UUID orderId, boolean success, String reason) {
}

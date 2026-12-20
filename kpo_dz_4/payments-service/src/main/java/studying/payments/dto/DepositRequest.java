package studying.payments.dto;

import java.math.BigDecimal;

/**
 * Запрос на пополнение счёта.
 *
 * @param amount сумма пополнения
 */
public record DepositRequest(BigDecimal amount) {
}

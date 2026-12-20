package studying.payments.dto;

import java.math.BigDecimal;
import studying.payments.entity.Account;

/**
 * Счёт в ответе API.
 *
 * @param userId идентификатор пользователя
 * @param balance баланс счёта
 */
public record AccountResponse(long userId, BigDecimal balance) {
    /**
     * Строит ответ по счёту.
     *
     * @param account счёт
     * @return ответ API
     */
    public static AccountResponse of(final Account account) {
        return new AccountResponse(account.getUserId(), account.getBalance());
    }
}

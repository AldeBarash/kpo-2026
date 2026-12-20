package studying.payments.service;

import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import studying.payments.entity.Account;
import studying.payments.exception.ApplicationErrorCode;
import studying.payments.exception.ApplicationException;
import studying.payments.repository.AccountRepository;

/** Работа со счетами: создание, пополнение, просмотр баланса. */
@Service
@RequiredArgsConstructor
public class AccountService {
    private static final int MAX_SCALE = 2;

    private final AccountRepository repository;

    /**
     * Создаёт счёт с нулевым балансом.
     *
     * @param userId идентификатор пользователя
     * @return созданный счёт
     */
    @Transactional
    public Account create(final long userId) {
        if (repository.existsById(userId)) {
            throw new ApplicationException(
                    ApplicationErrorCode.ACCOUNT_ALREADY_EXISTS,
                    "У пользователя " + userId + " уже есть счёт");
        }
        return repository.save(new Account(userId, BigDecimal.ZERO));
    }

    /**
     * Пополняет счёт на положительную сумму (не больше 2 знаков после запятой).
     *
     * @param userId идентификатор пользователя
     * @param amount сумма пополнения
     * @return счёт с новым балансом
     */
    @Transactional
    public Account deposit(final long userId, final BigDecimal amount) {
        if (amount == null || amount.signum() <= 0
                || amount.stripTrailingZeros().scale() > MAX_SCALE) {
            throw new ApplicationException(
                    ApplicationErrorCode.VALIDATION_ERROR,
                    "Сумма должна быть больше 0, "
                            + "не более 2 знаков после запятой");
        }
        if (repository.deposit(userId, amount) == 0) {
            throw notFound(userId);
        }
        return get(userId);
    }

    /**
     * Возвращает счёт пользователя.
     *
     * @param userId идентификатор пользователя
     * @return счёт
     */
    @Transactional(readOnly = true)
    public Account get(final long userId) {
        return repository.findById(userId)
                .orElseThrow(() -> notFound(userId));
    }

    private static ApplicationException notFound(final long userId) {
        return new ApplicationException(
                ApplicationErrorCode.ACCOUNT_NOT_FOUND,
                "Счёт пользователя " + userId + " не найден");
    }
}

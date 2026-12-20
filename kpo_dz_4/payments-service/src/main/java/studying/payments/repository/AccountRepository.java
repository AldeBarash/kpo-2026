package studying.payments.repository;

import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import studying.payments.entity.Account;

/** Доступ к счетам. */
public interface AccountRepository extends JpaRepository<Account, Long> {
    /**
     * Атомарно увеличивает баланс одним SQL-запросом.
     *
     * @param userId идентификатор пользователя
     * @param amount сумма пополнения
     * @return сколько счетов изменено (0, если счёта нет)
     */
    @Modifying(clearAutomatically = true)
    @Query("update Account a set a.balance = a.balance + :amount "
            + "where a.userId = :userId")
    int deposit(@Param("userId") long userId,
                @Param("amount") BigDecimal amount);

    /**
     * Атомарно списывает деньги, только если их хватает (аналог
     * Compare-and-Swap: проверка и списание в одном SQL-запросе).
     *
     * @param userId идентификатор пользователя
     * @param amount сумма списания
     * @return 1, если списано; 0, если счёта нет или не хватает денег
     */
    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update Account a set a.balance = a.balance - :amount "
            + "where a.userId = :userId and a.balance >= :amount")
    int withdraw(@Param("userId") long userId,
                 @Param("amount") BigDecimal amount);
}

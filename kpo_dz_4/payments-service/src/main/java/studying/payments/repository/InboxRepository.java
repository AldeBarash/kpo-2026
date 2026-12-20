package studying.payments.repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import studying.payments.entity.InboxMessage;

/** Доступ к входящим запросам на оплату. */
public interface InboxRepository extends JpaRepository<InboxMessage, UUID> {
    /**
     * Необработанные запросы в порядке получения (не больше 100 за раз).
     *
     * @return список запросов
     */
    List<InboxMessage> findTop100ByProcessedAtIsNullOrderByReceivedAtAsc();

    /**
     * Помечает запрос обработанным, если он ещё не был обработан.
     *
     * @param orderId идентификатор заказа
     * @param now время обработки
     * @return 1, если пометили; 0, если запрос уже обработан
     */
    @Transactional
    @Modifying
    @Query("update InboxMessage m set m.processedAt = :now "
            + "where m.orderId = :orderId and m.processedAt is null")
    int markProcessed(@Param("orderId") UUID orderId,
                      @Param("now") Instant now);
}

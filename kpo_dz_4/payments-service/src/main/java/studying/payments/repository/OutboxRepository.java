package studying.payments.repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import studying.payments.entity.OutboxMessage;

/** Доступ к сообщениям outbox. */
public interface OutboxRepository
        extends JpaRepository<OutboxMessage, UUID> {
    /**
     * Неотправленные сообщения в порядке создания (не больше 100 за раз).
     *
     * @return список сообщений
     */
    List<OutboxMessage> findTop100BySentAtIsNullOrderByCreatedAtAsc();

    /**
     * Помечает сообщение отправленным.
     *
     * @param id идентификатор сообщения
     * @param sentAt время отправки
     * @return сколько записей изменено
     */
    @Transactional
    @Modifying
    @Query("update OutboxMessage m set m.sentAt = :sentAt where m.id = :id")
    int markSent(@Param("id") UUID id, @Param("sentAt") Instant sentAt);
}

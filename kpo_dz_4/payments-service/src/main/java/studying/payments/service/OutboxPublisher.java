package studying.payments.service;

import java.time.Instant;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import studying.payments.config.Topics;
import studying.payments.entity.OutboxMessage;
import studying.payments.repository.OutboxRepository;

/** Переносит результаты оплаты из таблицы outbox в Kafka. */
@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisher {
    private static final long SEND_TIMEOUT_SECONDS = 5;

    private final OutboxRepository outbox;
    private final KafkaTemplate<String, String> kafka;

    /**
     * Отправляет неотправленные сообщения по порядку. Сообщение
     * помечается отправленным только после подтверждения от Kafka, поэтому
     * при сбое оно уйдёт повторно: доставка at-least-once.
     */
    @Scheduled(
            fixedDelayString = "${payments.outbox.interval-ms:1000}",
            initialDelayString = "${payments.outbox.initial-delay-ms:1000}")
    public void publish() {
        for (OutboxMessage message
                : outbox.findTop100BySentAtIsNullOrderByCreatedAtAsc()) {
            try {
                kafka.send(Topics.PAYMENT_RESULTS, message.getMessageKey(),
                                message.getPayload())
                        .orTimeout(SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                        .join();
                outbox.markSent(message.getId(), Instant.now());
            } catch (RuntimeException e) {
                log.warn("Kafka недоступна, повторю позже: {}", e.getMessage());
                return;
            }
        }
    }
}

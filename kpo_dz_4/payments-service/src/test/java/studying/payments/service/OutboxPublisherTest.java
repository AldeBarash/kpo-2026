package studying.payments.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import studying.payments.config.Topics;
import studying.payments.entity.OutboxMessage;
import studying.payments.repository.OutboxRepository;

/** Тесты {@link OutboxPublisher}: Kafka и репозиторий подменены. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Публикатор outbox (OutboxPublisher)")
class OutboxPublisherTest {
    private static final Instant NOW = Instant.parse("2026-12-15T10:00:00Z");

    @Mock
    private OutboxRepository outbox;

    @Mock
    private KafkaTemplate<String, String> kafka;

    private OutboxPublisher publisher;

    @BeforeEach
    void setUp() {
        publisher = new OutboxPublisher(outbox, kafka);
    }

    @DisplayName("отправляет результат в Kafka и помечает его отправленным")
    @Test
    void sendsAndMarksSent() {
        final OutboxMessage message = message("key-1");
        when(outbox.findTop100BySentAtIsNullOrderByCreatedAtAsc())
                .thenReturn(List.of(message));
        when(kafka.send(Topics.PAYMENT_RESULTS, "key-1", "{}"))
                .thenReturn(CompletableFuture.completedFuture(null));
        publisher.publish();
        verify(outbox).markSent(eq(message.getId()), any(Instant.class));
    }

    @DisplayName("при сбое Kafka сообщение не помечается, отправка прерывается")
    @Test
    void keepsMessageWhenKafkaFails() {
        when(outbox.findTop100BySentAtIsNullOrderByCreatedAtAsc())
                .thenReturn(List.of(message("key-1"), message("key-2")));
        when(kafka.send(Topics.PAYMENT_RESULTS, "key-1", "{}"))
                .thenReturn(CompletableFuture.failedFuture(
                        new IllegalStateException("Kafka недоступна")));
        publisher.publish();
        verify(outbox, never()).markSent(any(), any());
        verify(kafka, times(1)).send(anyString(), anyString(), anyString());
    }

    @DisplayName("если отправлять нечего, Kafka не вызывается")
    @Test
    void doesNothingWhenOutboxIsEmpty() {
        when(outbox.findTop100BySentAtIsNullOrderByCreatedAtAsc())
                .thenReturn(List.of());
        publisher.publish();
        verifyNoInteractions(kafka);
    }

    private static OutboxMessage message(final String key) {
        return new OutboxMessage(UUID.randomUUID(), key, "{}", NOW, null);
    }
}

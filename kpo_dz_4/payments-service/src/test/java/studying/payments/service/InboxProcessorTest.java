package studying.payments.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import studying.payments.entity.InboxMessage;
import studying.payments.repository.InboxRepository;

/** Тесты {@link InboxProcessor}: репозиторий и сервис подменены. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Обработчик inbox (InboxProcessor)")
class InboxProcessorTest {
    private static final Instant NOW = Instant.parse("2026-12-15T10:00:00Z");

    @Mock
    private InboxRepository inbox;

    @Mock
    private PaymentService payments;

    private InboxProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new InboxProcessor(inbox, payments);
    }

    @DisplayName("обрабатывает каждый необработанный запрос")
    @Test
    void processesEveryPendingMessage() {
        final InboxMessage first = message();
        final InboxMessage second = message();
        when(inbox.findTop100ByProcessedAtIsNullOrderByReceivedAtAsc())
                .thenReturn(List.of(first, second));
        processor.processPending();
        verify(payments).process(first);
        verify(payments).process(second);
    }

    @DisplayName("если запросов нет, оплата не вызывается")
    @Test
    void doesNothingWhenInboxIsEmpty() {
        when(inbox.findTop100ByProcessedAtIsNullOrderByReceivedAtAsc())
                .thenReturn(List.of());
        processor.processPending();
        verifyNoInteractions(payments);
    }

    private static InboxMessage message() {
        return new InboxMessage(UUID.randomUUID(), 7L, BigDecimal.TEN, NOW,
                null);
    }
}

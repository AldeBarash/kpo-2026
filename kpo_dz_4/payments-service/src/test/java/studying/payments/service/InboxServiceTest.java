package studying.payments.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import studying.payments.dto.PaymentRequest;
import studying.payments.entity.InboxMessage;
import studying.payments.repository.InboxRepository;

/** Тесты {@link InboxService}: репозиторий подменён. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Inbox (InboxService)")
class InboxServiceTest {
    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final PaymentRequest REQUEST =
            new PaymentRequest(ORDER_ID, 7L, new BigDecimal("100"));

    @Mock
    private InboxRepository repository;

    private InboxService service;

    @BeforeEach
    void setUp() {
        service = new InboxService(repository);
    }

    @DisplayName("новый запрос сохраняется в inbox как необработанный")
    @Test
    void savesNewRequest() {
        when(repository.existsById(ORDER_ID)).thenReturn(false);
        assertTrue(service.receive(REQUEST));
        final ArgumentCaptor<InboxMessage> captor =
                ArgumentCaptor.forClass(InboxMessage.class);
        verify(repository).save(captor.capture());
        final InboxMessage saved = captor.getValue();
        assertEquals(ORDER_ID, saved.getOrderId());
        assertEquals(7L, saved.getUserId().longValue());
        assertEquals(0, new BigDecimal("100").compareTo(saved.getAmount()));
        assertNull(saved.getProcessedAt());
    }

    @DisplayName("дубликат запроса не сохраняется повторно")
    @Test
    void skipsDuplicate() {
        when(repository.existsById(ORDER_ID)).thenReturn(true);
        assertFalse(service.receive(REQUEST));
        verify(repository, never()).save(any(InboxMessage.class));
    }
}

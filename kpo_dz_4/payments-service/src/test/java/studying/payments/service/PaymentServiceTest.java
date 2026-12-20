package studying.payments.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import studying.payments.entity.InboxMessage;
import studying.payments.entity.OutboxMessage;
import studying.payments.repository.AccountRepository;
import studying.payments.repository.InboxRepository;
import studying.payments.repository.OutboxRepository;
import tools.jackson.databind.json.JsonMapper;

/** Тесты {@link PaymentService}: репозитории подменены. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Оплата заказа (PaymentService)")
class PaymentServiceTest {
    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final BigDecimal AMOUNT = new BigDecimal("100");
    private static final InboxMessage MESSAGE = new InboxMessage(ORDER_ID,
            7L, AMOUNT, Instant.parse("2026-12-15T10:00:00Z"), null);

    @Mock
    private InboxRepository inbox;

    @Mock
    private AccountRepository accounts;

    @Mock
    private OutboxRepository outbox;

    private PaymentService service;

    @BeforeEach
    void setUp() {
        service = new PaymentService(inbox, accounts, outbox,
                JsonMapper.builder().build());
    }

    @DisplayName("при достаточном балансе списывает деньги и пишет success")
    @Test
    void paysSuccessfully() {
        when(inbox.markProcessed(eq(ORDER_ID), any(Instant.class)))
                .thenReturn(1);
        when(accounts.withdraw(7L, AMOUNT)).thenReturn(1);
        assertTrue(service.process(MESSAGE));
        final OutboxMessage sent = savedOutbox();
        assertEquals(ORDER_ID.toString(), sent.getMessageKey());
        assertTrue(sent.getPayload().contains("\"success\":true"));
    }

    @DisplayName("если денег не хватает, пишет INSUFFICIENT_FUNDS")
    @Test
    void failsWhenNotEnoughMoney() {
        when(inbox.markProcessed(eq(ORDER_ID), any(Instant.class)))
                .thenReturn(1);
        when(accounts.withdraw(7L, AMOUNT)).thenReturn(0);
        when(accounts.existsById(7L)).thenReturn(true);
        assertTrue(service.process(MESSAGE));
        final OutboxMessage sent = savedOutbox();
        assertTrue(sent.getPayload().contains("\"success\":false"));
        assertTrue(sent.getPayload().contains("INSUFFICIENT_FUNDS"));
    }

    @DisplayName("если счёта нет, пишет ACCOUNT_NOT_FOUND")
    @Test
    void failsWhenNoAccount() {
        when(inbox.markProcessed(eq(ORDER_ID), any(Instant.class)))
                .thenReturn(1);
        when(accounts.withdraw(7L, AMOUNT)).thenReturn(0);
        when(accounts.existsById(7L)).thenReturn(false);
        assertTrue(service.process(MESSAGE));
        assertTrue(savedOutbox().getPayload().contains("ACCOUNT_NOT_FOUND"));
    }

    @DisplayName("уже обработанный запрос не списывает деньги повторно")
    @Test
    void skipsAlreadyProcessed() {
        when(inbox.markProcessed(eq(ORDER_ID), any(Instant.class)))
                .thenReturn(0);
        assertFalse(service.process(MESSAGE));
        verifyNoInteractions(accounts, outbox);
    }

    private OutboxMessage savedOutbox() {
        final ArgumentCaptor<OutboxMessage> captor =
                ArgumentCaptor.forClass(OutboxMessage.class);
        verify(outbox).save(captor.capture());
        return captor.getValue();
    }
}

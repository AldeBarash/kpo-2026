package studying.payments.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import studying.payments.entity.Account;
import studying.payments.entity.InboxMessage;
import studying.payments.entity.OutboxMessage;
import studying.payments.repository.AccountRepository;
import studying.payments.repository.InboxRepository;
import studying.payments.repository.OutboxRepository;

/** Оплата на настоящей базе (H2): деньги списываются не более одного раза. */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Оплата: списание и результат в базе")
class PaymentFlowIntegrationTest {
    @Autowired
    private PaymentService payments;

    @Autowired
    private AccountRepository accounts;

    @Autowired
    private InboxRepository inbox;

    @Autowired
    private OutboxRepository outbox;

    @DisplayName("повторная обработка того же заказа не списывает деньги вновь")
    @Test
    void debitsOnlyOnce() {
        accounts.save(new Account(101L, new BigDecimal("100")));
        final InboxMessage message = request(101L, "60");
        assertTrue(payments.process(message));
        assertFalse(payments.process(message));
        assertEquals(0, new BigDecimal("40").compareTo(balance(101L)));
        final List<String> results = results(message.getOrderId());
        assertEquals(1, results.size());
        assertTrue(results.get(0).contains("\"success\":true"));
    }

    @DisplayName("при нехватке денег баланс не меняется, результат: отказ")
    @Test
    void keepsBalanceWhenNotEnoughMoney() {
        accounts.save(new Account(102L, new BigDecimal("10")));
        final InboxMessage message = request(102L, "50");
        assertTrue(payments.process(message));
        assertEquals(0, new BigDecimal("10").compareTo(balance(102L)));
        assertTrue(results(message.getOrderId()).get(0)
                .contains("INSUFFICIENT_FUNDS"));
    }

    @DisplayName("если у пользователя нет счёта, результат: отказ")
    @Test
    void failsWithoutAccount() {
        final InboxMessage message = request(103L, "50");
        assertTrue(payments.process(message));
        assertTrue(results(message.getOrderId()).get(0)
                .contains("ACCOUNT_NOT_FOUND"));
    }

    private InboxMessage request(final long userId, final String amount) {
        return inbox.save(new InboxMessage(UUID.randomUUID(), userId,
                new BigDecimal(amount), Instant.now(), null));
    }

    private BigDecimal balance(final long userId) {
        return accounts.findById(userId).orElseThrow().getBalance();
    }

    private List<String> results(final UUID orderId) {
        return outbox.findAll().stream()
                .filter(m -> m.getMessageKey().equals(orderId.toString()))
                .map(OutboxMessage::getPayload)
                .toList();
    }
}

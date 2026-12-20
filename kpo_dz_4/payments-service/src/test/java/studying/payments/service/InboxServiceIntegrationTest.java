package studying.payments.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import studying.payments.dto.PaymentRequest;
import studying.payments.repository.InboxRepository;

/** Inbox на настоящей базе: повторная доставка не создаёт вторую запись. */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Inbox: дубликаты сообщений")
class InboxServiceIntegrationTest {
    @DisplayName("второй приём того же запроса игнорируется")
    @Test
    void ignoresDuplicate(@Autowired final InboxService service,
                          @Autowired final InboxRepository repository) {
        final PaymentRequest request =
                new PaymentRequest(UUID.randomUUID(), 5L, new BigDecimal("30"));
        assertTrue(service.receive(request));
        assertFalse(service.receive(request));
        final long rows = repository.findAll().stream()
                .filter(m -> m.getOrderId().equals(request.orderId()))
                .count();
        assertEquals(1, rows);
    }
}

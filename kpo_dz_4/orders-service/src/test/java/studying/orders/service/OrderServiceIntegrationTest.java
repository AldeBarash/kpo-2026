package studying.orders.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import studying.orders.entity.ShopOrder;
import studying.orders.repository.OutboxRepository;

/** Заказ и сообщение outbox сохраняются в базе вместе. */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Создание заказа: заказ и outbox в базе")
class OrderServiceIntegrationTest {
    @DisplayName("после создания заказа в outbox есть неотправленное сообщение")
    @Test
    void savesOrderAndOutbox(@Autowired final OrderService service,
                             @Autowired final OutboxRepository outbox) {
        final ShopOrder order = service.create(21L, new BigDecimal("15"),
                "Ручка");
        final boolean found = outbox.findAll().stream()
                .anyMatch(m -> m.getMessageKey().equals(
                        order.getId().toString()) && m.getSentAt() == null);

        assertTrue(found);
    }
}

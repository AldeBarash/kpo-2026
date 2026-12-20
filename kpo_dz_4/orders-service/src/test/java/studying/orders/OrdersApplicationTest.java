package studying.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import studying.orders.entity.OrderStatus;
import studying.orders.entity.OutboxMessage;
import studying.orders.entity.ShopOrder;
import studying.orders.repository.OrderRepository;
import studying.orders.repository.OutboxRepository;

/** Проверка запуска сервиса целиком: H2 вместо PostgreSQL. */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Приложение: Orders Service")
class OrdersApplicationTest {
    private static final Instant NOW = Instant.parse("2026-12-15T10:00:00Z");
    @DisplayName("заказ сохраняется, читается и находится по пользователю")
    @Test
    void savesAndReadsOrder(@Autowired final OrderRepository repository) {
        final UUID id = UUID.randomUUID();
        repository.save(new ShopOrder(id, 7L, new BigDecimal("120.50"),
                "Кружка", OrderStatus.NEW, NOW));
        final ShopOrder found = repository.findById(id).orElseThrow();
        assertEquals(id, found.getId());
        assertEquals(7L, found.getUserId().longValue());
        assertEquals(0, new BigDecimal("120.50").compareTo(found.getAmount()));
        assertEquals("Кружка", found.getDescription());
        assertEquals(OrderStatus.NEW, found.getStatus());
        assertEquals(NOW, found.getCreatedAt());
        assertEquals(1, repository.findByUserIdOrderByCreatedAtDesc(7L).size());
    }
    @DisplayName("сообщение outbox сохраняется и читается")
    @Test
    void savesAndReadsOutboxMessage(
            @Autowired final OutboxRepository repository) {
        final UUID id = UUID.randomUUID();
        repository.save(new OutboxMessage(id, "key-1", "{}", NOW, null));
        final OutboxMessage found = repository.findById(id).orElseThrow();
        assertEquals(id, found.getId());
        assertEquals("key-1", found.getMessageKey());
        assertEquals("{}", found.getPayload());
        assertEquals(NOW, found.getCreatedAt());
        assertNull(found.getSentAt());
    }
}

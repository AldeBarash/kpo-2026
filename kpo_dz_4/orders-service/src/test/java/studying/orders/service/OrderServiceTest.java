package studying.orders.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import studying.orders.entity.OrderStatus;
import studying.orders.entity.OutboxMessage;
import studying.orders.entity.ShopOrder;
import studying.orders.exception.ApplicationErrorCode;
import studying.orders.exception.ApplicationException;
import studying.orders.repository.OrderRepository;
import studying.orders.repository.OutboxRepository;
import tools.jackson.databind.json.JsonMapper;

/** Тесты {@link OrderService}: репозитории подменены. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Сервис заказов (OrderService)")
class OrderServiceTest {
    private static final long USER_ID = 7L;
    private static final BigDecimal AMOUNT = new BigDecimal("100");

    @Mock
    private OrderRepository orders;

    @Mock
    private OutboxRepository outbox;

    private OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(orders, outbox,
                JsonMapper.builder().build());
    }

    @DisplayName("создаёт заказ NEW и сообщение в outbox")
    @Test
    void createsOrderAndOutboxMessage() {
        when(orders.save(any(ShopOrder.class)))
                .thenAnswer(call -> call.getArgument(0));
        final ShopOrder order = service.create(USER_ID, AMOUNT, " Кружка ");
        assertEquals(OrderStatus.NEW, order.getStatus());
        assertEquals("Кружка", order.getDescription());
        final ArgumentCaptor<OutboxMessage> captor =
                ArgumentCaptor.forClass(OutboxMessage.class);
        verify(outbox).save(captor.capture());
        final OutboxMessage message = captor.getValue();
        assertEquals(order.getId().toString(), message.getMessageKey());
        assertTrue(message.getPayload().contains(order.getId().toString()));
        assertTrue(message.getPayload().contains("\"userId\":7"));
        assertNull(message.getSentAt());
    }

    @DisplayName("не создаёт заказ с некорректной суммой")
    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "1.234"})
    void rejectsInvalidAmount(final String amount) {
        final BigDecimal value = new BigDecimal(amount);
        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.create(USER_ID, value, "Кружка"));
        assertEquals(ApplicationErrorCode.VALIDATION_ERROR, ex.getCode());
        verifyNoInteractions(orders, outbox);
    }

    @DisplayName("не создаёт заказ без суммы")
    @Test
    void rejectsNullAmount() {
        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.create(USER_ID, null, "Кружка"));
        assertEquals(ApplicationErrorCode.VALIDATION_ERROR, ex.getCode());
    }

    @DisplayName("не создаёт заказ с пустым описанием")
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsBlankDescription(final String description) {
        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.create(USER_ID, AMOUNT, description));
        assertEquals(ApplicationErrorCode.VALIDATION_ERROR, ex.getCode());
        verifyNoInteractions(orders, outbox);
    }

    @DisplayName("возвращает список заказов пользователя")
    @Test
    void listsOrders() {
        final List<ShopOrder> expected = List.of(order(UUID.randomUUID()));
        when(orders.findByUserIdOrderByCreatedAtDesc(USER_ID))
                .thenReturn(expected);
        assertEquals(expected, service.list(USER_ID));
    }

    @DisplayName("возвращает свой заказ")
    @Test
    void returnsOwnOrder() {
        final UUID id = UUID.randomUUID();
        final ShopOrder order = order(id);
        when(orders.findById(id)).thenReturn(Optional.of(order));
        assertEquals(order, service.get(USER_ID, id));
    }

    @DisplayName("чужой заказ считается ненайденным")
    @Test
    void hidesForeignOrder() {
        final UUID id = UUID.randomUUID();
        when(orders.findById(id)).thenReturn(Optional.of(order(id)));
        final ApplicationException ex = assertThrows(
                ApplicationException.class, () -> service.get(8L, id));
        assertEquals(ApplicationErrorCode.ORDER_NOT_FOUND, ex.getCode());
    }

    @DisplayName("несуществующий заказ: ORDER_NOT_FOUND")
    @Test
    void missingOrder() {
        final UUID id = UUID.randomUUID();
        when(orders.findById(id)).thenReturn(Optional.empty());
        final ApplicationException ex = assertThrows(
                ApplicationException.class, () -> service.get(USER_ID, id));
        assertEquals(ApplicationErrorCode.ORDER_NOT_FOUND, ex.getCode());
    }

    private static ShopOrder order(final UUID id) {
        return new ShopOrder(id, USER_ID, AMOUNT, "Кружка", OrderStatus.NEW,
                Instant.parse("2026-12-15T10:00:00Z"));
    }
}

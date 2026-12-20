package studying.orders.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import studying.orders.dto.PaymentResult;
import studying.orders.entity.OrderStatus;
import studying.orders.repository.OrderRepository;
import studying.orders.repository.OutboxRepository;
import tools.jackson.databind.json.JsonMapper;

/** Тесты приёма результата оплаты в {@link OrderService}. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Сервис заказов: результат оплаты")
class OrderServicePaymentResultTest {
    private static final UUID ID = UUID.randomUUID();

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

    @DisplayName("успешная оплата переводит заказ из NEW в FINISHED")
    @Test
    void finishesOrder() {
        when(orders.changeStatus(ID, OrderStatus.FINISHED, OrderStatus.NEW))
                .thenReturn(1);
        service.applyPaymentResult(new PaymentResult(ID, true, "OK"));
        verify(orders).changeStatus(ID, OrderStatus.FINISHED,
                OrderStatus.NEW);
    }

    @DisplayName("неуспешная оплата переводит заказ из NEW в CANCELLED")
    @Test
    void cancelsOrder() {
        when(orders.changeStatus(ID, OrderStatus.CANCELLED, OrderStatus.NEW))
                .thenReturn(1);
        service.applyPaymentResult(
                new PaymentResult(ID, false, "INSUFFICIENT_FUNDS"));
        verify(orders).changeStatus(ID, OrderStatus.CANCELLED,
                OrderStatus.NEW);
    }

    @DisplayName("повторный результат ничего не меняет и не вызывает ошибку")
    @Test
    void ignoresRepeatedResult() {
        when(orders.changeStatus(ID, OrderStatus.FINISHED, OrderStatus.NEW))
                .thenReturn(0);
        service.applyPaymentResult(new PaymentResult(ID, true, "OK"));
        verify(orders).changeStatus(ID, OrderStatus.FINISHED,
                OrderStatus.NEW);
    }
}

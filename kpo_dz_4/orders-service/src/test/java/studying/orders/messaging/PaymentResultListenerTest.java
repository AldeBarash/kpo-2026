package studying.orders.messaging;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import studying.orders.dto.PaymentResult;
import studying.orders.service.OrderService;
import tools.jackson.databind.json.JsonMapper;

/** Тесты {@link PaymentResultListener}: сервис подменён. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Приём результатов оплаты (PaymentResultListener)")
class PaymentResultListenerTest {
    @Mock
    private OrderService service;

    private PaymentResultListener listener;

    @BeforeEach
    void setUp() {
        listener = new PaymentResultListener(service,
                JsonMapper.builder().build());
    }

    @DisplayName("разбирает JSON и передаёт результат в сервис заказов")
    @Test
    void passesResultToService() {
        final UUID id = UUID.randomUUID();
        listener.onMessage("{\"orderId\":\"" + id
                + "\",\"success\":true,\"reason\":\"OK\"}");
        verify(service).applyPaymentResult(new PaymentResult(id, true, "OK"));
    }

    @DisplayName("некорректный JSON приводит к ошибке и не доходит до сервиса")
    @Test
    void rejectsBrokenJson() {
        assertThrows(RuntimeException.class,
                () -> listener.onMessage("это не json"));
        verifyNoInteractions(service);
    }
}

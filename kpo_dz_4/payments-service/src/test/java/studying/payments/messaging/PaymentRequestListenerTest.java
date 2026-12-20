package studying.payments.messaging;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import studying.payments.dto.PaymentRequest;
import studying.payments.service.InboxService;
import tools.jackson.databind.json.JsonMapper;

/** Тесты {@link PaymentRequestListener}: inbox подменён. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Приём сообщений из Kafka (PaymentRequestListener)")
class PaymentRequestListenerTest {
    @Mock
    private InboxService inbox;

    private PaymentRequestListener listener;

    @BeforeEach
    void setUp() {
        listener = new PaymentRequestListener(inbox,
                JsonMapper.builder().build());
    }

    @DisplayName("разбирает JSON и передаёт запрос в inbox")
    @Test
    void passesRequestToInbox() {
        final UUID id = UUID.randomUUID();
        listener.onMessage("{\"orderId\":\"" + id
                + "\",\"userId\":7,\"amount\":100}");
        verify(inbox).receive(new PaymentRequest(id, 7L,
                new BigDecimal("100")));
    }

    @DisplayName("некорректный JSON приводит к ошибке и не попадает в inbox")
    @Test
    void rejectsBrokenJson() {
        assertThrows(RuntimeException.class,
                () -> listener.onMessage("это не json"));
        verifyNoInteractions(inbox);
    }
}

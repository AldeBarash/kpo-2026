package studying.payments.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import studying.payments.config.Topics;
import studying.payments.dto.PaymentRequest;
import studying.payments.service.InboxService;
import tools.jackson.databind.json.JsonMapper;

/** Читает запросы на оплату из Kafka и передаёт их в inbox. */
@Component
@RequiredArgsConstructor
public class PaymentRequestListener {
    private final InboxService inbox;
    private final JsonMapper jsonMapper;

    /**
     * Обрабатывает одно сообщение из топика запросов на оплату.
     *
     * @param payload тело сообщения (JSON)
     */
    @KafkaListener(topics = Topics.PAYMENT_REQUESTS)
    public void onMessage(final String payload) {
        inbox.receive(jsonMapper.readValue(payload, PaymentRequest.class));
    }
}

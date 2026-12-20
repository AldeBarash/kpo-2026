package studying.orders.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import studying.orders.config.Topics;
import studying.orders.dto.PaymentResult;
import studying.orders.service.OrderService;
import tools.jackson.databind.json.JsonMapper;

/** Читает результаты оплаты из Kafka и обновляет статусы заказов. */
@Component
@RequiredArgsConstructor
public class PaymentResultListener {
    private final OrderService service;
    private final JsonMapper jsonMapper;

    /**
     * Обрабатывает одно сообщение из топика результатов оплаты.
     *
     * @param payload тело сообщения (JSON)
     */
    @KafkaListener(topics = Topics.PAYMENT_RESULTS)
    public void onMessage(final String payload) {
        service.applyPaymentResult(
                jsonMapper.readValue(payload, PaymentResult.class));
    }
}

package studying.payments.service;

import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import studying.payments.dto.PaymentResult;
import studying.payments.entity.InboxMessage;
import studying.payments.entity.OutboxMessage;
import studying.payments.repository.AccountRepository;
import studying.payments.repository.InboxRepository;
import studying.payments.repository.OutboxRepository;
import tools.jackson.databind.json.JsonMapper;

/** Inbox, часть 2: оплата заказа и запись результата в outbox. */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {
    private static final String REASON_OK = "OK";
    private static final String REASON_NO_ACCOUNT = "ACCOUNT_NOT_FOUND";
    private static final String REASON_NO_MONEY = "INSUFFICIENT_FUNDS";

    private final InboxRepository inbox;
    private final AccountRepository accounts;
    private final OutboxRepository outbox;
    private final JsonMapper jsonMapper;

    /**
     * Обрабатывает запрос в одной транзакции: помечает его обработанным,
     * списывает деньги и кладёт результат в outbox. Если что-то упадёт,
     * откатится всё сразу, а запрос будет обработан заново.
     *
     * @param message запрос из inbox
     * @return true, если запрос обработан сейчас; false, если уже был
     */
    @Transactional
    public boolean process(final InboxMessage message) {
        final Instant now = Instant.now();
        if (inbox.markProcessed(message.getOrderId(), now) == 0) {
            return false;
        }
        final PaymentResult result = pay(message);
        log.info("Заказ {}: {}", result.orderId(), result.reason());
        outbox.save(new OutboxMessage(UUID.randomUUID(),
                result.orderId().toString(),
                jsonMapper.writeValueAsString(result), now, null));
        return true;
    }

    private PaymentResult pay(final InboxMessage message) {
        final UUID orderId = message.getOrderId();
        if (accounts.withdraw(message.getUserId(), message.getAmount()) > 0) {
            return new PaymentResult(orderId, true, REASON_OK);
        }
        if (accounts.existsById(message.getUserId())) {
            return new PaymentResult(orderId, false, REASON_NO_MONEY);
        }
        return new PaymentResult(orderId, false, REASON_NO_ACCOUNT);
    }
}

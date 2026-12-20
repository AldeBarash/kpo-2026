package studying.payments.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import studying.payments.entity.InboxMessage;
import studying.payments.repository.InboxRepository;

/** Периодически обрабатывает необработанные запросы из inbox. */
@Component
@RequiredArgsConstructor
public class InboxProcessor {
    private final InboxRepository inbox;
    private final PaymentService payments;

    /** Берёт необработанные запросы по порядку и оплачивает их. */
    @Scheduled(
            fixedDelayString = "${payments.inbox.interval-ms:1000}",
            initialDelayString = "${payments.inbox.initial-delay-ms:1000}")
    public void processPending() {
        for (InboxMessage message
                : inbox.findTop100ByProcessedAtIsNullOrderByReceivedAtAsc()) {
            payments.process(message);
        }
    }
}

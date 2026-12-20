package studying.payments.service;

import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import studying.payments.dto.PaymentRequest;
import studying.payments.entity.InboxMessage;
import studying.payments.repository.InboxRepository;

/** Inbox, часть 1: сохраняет полученные запросы на оплату в базу. */
@Slf4j
@Service
@RequiredArgsConstructor
public class InboxService {
    private final InboxRepository repository;

    /**
     * Сохраняет запрос в inbox; запрос по уже известному заказу пропускается.
     *
     * @param request запрос на оплату
     * @return true, если запрос новый; false, если это дубликат
     */
    @Transactional
    public boolean receive(final PaymentRequest request) {
        if (repository.existsById(request.orderId())) {
            log.info("Дубликат запроса по заказу {}, пропускаю",
                    request.orderId());
            return false;
        }
        repository.save(new InboxMessage(request.orderId(), request.userId(),
                request.amount(), Instant.now(), null));
        return true;
    }
}

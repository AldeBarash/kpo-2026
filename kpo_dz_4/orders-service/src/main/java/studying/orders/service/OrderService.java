package studying.orders.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import studying.orders.dto.PaymentRequest;
import studying.orders.dto.PaymentResult;
import studying.orders.entity.OrderStatus;
import studying.orders.entity.OutboxMessage;
import studying.orders.entity.ShopOrder;
import studying.orders.exception.ApplicationErrorCode;
import studying.orders.exception.ApplicationException;
import studying.orders.repository.OrderRepository;
import studying.orders.repository.OutboxRepository;
import tools.jackson.databind.json.JsonMapper;

/** Заказы: создание (вместе с сообщением в outbox), список, просмотр. */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {
    private static final int MAX_SCALE = 2;

    private final OrderRepository orders;
    private final OutboxRepository outbox;
    private final JsonMapper jsonMapper;

    /**
     * Создаёт заказ и в той же транзакции кладёт в outbox задачу на оплату.
     *
     * @param userId идентификатор пользователя
     * @param amount сумма заказа
     * @param description описание заказа
     * @return созданный заказ со статусом NEW
     */
    @Transactional
    public ShopOrder create(final long userId, final BigDecimal amount,
                            final String description) {
        validate(amount, description);
        final Instant now = Instant.now();
        final ShopOrder order = orders.save(new ShopOrder(UUID.randomUUID(),
                userId, amount, description.trim(), OrderStatus.NEW, now));
        final PaymentRequest request =
                new PaymentRequest(order.getId(), userId, amount);
        outbox.save(new OutboxMessage(UUID.randomUUID(),
                order.getId().toString(),
                jsonMapper.writeValueAsString(request), now, null));
        return order;
    }

    /**
     * Применяет результат оплаты: NEW становится FINISHED или CANCELLED.
     * Операция идемпотентна: повторное сообщение ничего не меняет, потому
     * что статус меняется только у заказа, который всё ещё в NEW.
     *
     * @param result результат оплаты из Payments Service
     */
    @Transactional
    public void applyPaymentResult(final PaymentResult result) {
        final OrderStatus status = statusFor(result);
        final int changed = orders.changeStatus(result.orderId(), status,
                OrderStatus.NEW);
        if (changed == 0) {
            log.info("Заказ {}: результат уже применён или заказа нет",
                    result.orderId());
            return;
        }
        log.info("Заказ {}: статус {} ({})", result.orderId(), status,
                result.reason());
    }

    /**
     * Возвращает заказы пользователя, новые сверху.
     *
     * @param userId идентификатор пользователя
     * @return список заказов
     */
    @Transactional(readOnly = true)
    public List<ShopOrder> list(final long userId) {
        return orders.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * Возвращает заказ пользователя; чужой заказ считается ненайденным.
     *
     * @param userId идентификатор пользователя
     * @param orderId идентификатор заказа
     * @return заказ
     */
    @Transactional(readOnly = true)
    public ShopOrder get(final long userId, final UUID orderId) {
        return orders.findById(orderId)
                .filter(order -> order.getUserId() == userId)
                .orElseThrow(() -> new ApplicationException(
                        ApplicationErrorCode.ORDER_NOT_FOUND,
                        "Заказ " + orderId + " не найден"));
    }

    private static OrderStatus statusFor(final PaymentResult result) {
        if (result.success()) {
            return OrderStatus.FINISHED;
        }
        return OrderStatus.CANCELLED;
    }

    private static void validate(final BigDecimal amount,
                                 final String description) {
        if (amount == null || amount.signum() <= 0
                || amount.stripTrailingZeros().scale() > MAX_SCALE) {
            throw new ApplicationException(
                    ApplicationErrorCode.VALIDATION_ERROR,
                    "Сумма должна быть больше 0, "
                            + "не более 2 знаков после запятой");
        }
        if (description == null || description.isBlank()) {
            throw new ApplicationException(
                    ApplicationErrorCode.VALIDATION_ERROR,
                    "Описание заказа не может быть пустым");
        }
    }
}

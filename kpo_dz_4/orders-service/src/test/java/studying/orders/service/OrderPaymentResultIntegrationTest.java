package studying.orders.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import studying.orders.dto.PaymentResult;
import studying.orders.entity.OrderStatus;
import studying.orders.entity.ShopOrder;

/** Статус заказа после результата оплаты, на настоящей базе (H2). */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Заказ: смена статуса по результату оплаты")
class OrderPaymentResultIntegrationTest {
    @Autowired
    private OrderService service;

    @DisplayName("первый результат применяется, более поздний игнорируется")
    @Test
    void appliesOnlyFirstResult() {
        final ShopOrder order = service.create(31L, new BigDecimal("20"),
                "Блокнот");
        service.applyPaymentResult(
                new PaymentResult(order.getId(), true, "OK"));
        service.applyPaymentResult(new PaymentResult(order.getId(), false,
                "INSUFFICIENT_FUNDS"));
        assertEquals(OrderStatus.FINISHED,
                service.get(31L, order.getId()).getStatus());
    }

    @DisplayName("неуспешная оплата отменяет заказ")
    @Test
    void cancelsOnFailure() {
        final ShopOrder order = service.create(32L, new BigDecimal("20"),
                "Тетрадь");
        service.applyPaymentResult(new PaymentResult(order.getId(), false,
                "ACCOUNT_NOT_FOUND"));
        assertEquals(OrderStatus.CANCELLED,
                service.get(32L, order.getId()).getStatus());
    }
}

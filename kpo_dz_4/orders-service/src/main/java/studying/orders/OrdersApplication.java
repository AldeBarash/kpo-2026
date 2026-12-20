package studying.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Точка входа: Orders Service. */
@SpringBootApplication(proxyBeanMethods = false)
@EnableScheduling
public final class OrdersApplication {
    private OrdersApplication() {
    }

    /**
     * Запускает сервис.
     *
     * @param args - аргументы командной строки (не используются)
     */
    public static void main(final String[] args) {
        SpringApplication.run(OrdersApplication.class, args);
    }
}

package studying.payments;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Точка входа: Payments Service. */
@SpringBootApplication(proxyBeanMethods = false)
@EnableScheduling
public final class PaymentsApplication {
    private PaymentsApplication() {
    }

    /**
     * Запускает сервис.
     *
     * @param args - аргументы командной строки (не используются)
     */
    public static void main(final String[] args) {
        SpringApplication.run(PaymentsApplication.class, args);
    }
}

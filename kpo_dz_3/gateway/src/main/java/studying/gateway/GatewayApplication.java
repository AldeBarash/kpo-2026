package studying.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Точка входа: API Gateway. */
@SpringBootApplication(proxyBeanMethods = false)
public final class GatewayApplication {
    private GatewayApplication() {
    }

    /**
     * Запускает сервис.
     *
     * @param args - аргументы командной строки (не используются)
     */
    public static void main(final String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}

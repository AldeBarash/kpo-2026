package studying.store;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Точка входа: File Storing Service. */
@SpringBootApplication(proxyBeanMethods = false)
public final class StoreApplication {
    private StoreApplication() {
    }

    /**
     * Запускает сервис.
     *
     * @param args - аргументы командной строки (не используются)
     */
    public static void main(final String[] args) {
        SpringApplication.run(StoreApplication.class, args);
    }
}

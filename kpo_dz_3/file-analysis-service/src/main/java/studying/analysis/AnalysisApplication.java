package studying.analysis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Точка входа: File Analysis Service. */
@SpringBootApplication(proxyBeanMethods = false)
public final class AnalysisApplication {
    private AnalysisApplication() {
    }

    /**
     * Запускает сервис.
     *
     * @param args - аргументы командной строки (не используются)
     */
    public static void main(final String[] args) {
        SpringApplication.run(AnalysisApplication.class, args);
    }
}

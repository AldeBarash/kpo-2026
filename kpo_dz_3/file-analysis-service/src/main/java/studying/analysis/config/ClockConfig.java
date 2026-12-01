package studying.analysis.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Конфигурация часов: в тестах их можно подменить фиксированными. */
@Configuration(proxyBeanMethods = false)
public class ClockConfig {
    /**
     * Создаёт системные часы в UTC.
     *
     * @return часы
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}

package studying.store.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Часы приложения: в тестах их можно заменить на фиксированные. */
@Configuration(proxyBeanMethods = false)
public class ClockConfig {
    /** @return системные часы в UTC */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}

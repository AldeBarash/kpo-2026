package studying.gateway.config;

import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** HTTP-клиент для обращений в сервисы: с короткими таймаутами. */
@Configuration(proxyBeanMethods = false)
public class ClientConfig {
    private static final int CONNECT_TIMEOUT_SECONDS = 2;
    private static final int READ_TIMEOUT_SECONDS = 10;

    /**
     * Создаёт клиент: HTTP/1.1, ожидание соединения 2 с, ответа 10 с.
     *
     * @return клиент для обращений в сервисы
     */
    @Bean
    public RestClient restClient() {
        final HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(
                        Duration.ofSeconds(CONNECT_TIMEOUT_SECONDS))
                .build();
        final JdkClientHttpRequestFactory factory =
                new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(READ_TIMEOUT_SECONDS));
        return RestClient.builder().requestFactory(factory).build();
    }
}

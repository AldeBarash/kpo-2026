package studying.gateway.config;

import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import studying.gateway.client.AnalysisClient;
import studying.gateway.client.StoreClient;

/** Создаёт клиентов к другим сервисам с таймаутами. */
@Configuration(proxyBeanMethods = false)
public class ClientConfig {
    /**
     * Создаёт клиент File Storing Service.
     *
     * @param url адрес сервиса
     * @param connectSeconds таймаут соединения в секундах
     * @param readSeconds таймаут ответа в секундах
     * @return клиент
     */
    @Bean
    public StoreClient storeClient(
            @Value("${gateway.store-url}") final String url,
            @Value("${gateway.connect-timeout-seconds}")
            final int connectSeconds,
            @Value("${gateway.read-timeout-seconds}")
            final int readSeconds) {
        return new StoreClient(restClient(url, connectSeconds, readSeconds));
    }

    /**
     * Создаёт клиент File Analysis Service.
     *
     * @param url адрес сервиса
     * @param connectSeconds таймаут соединения в секундах
     * @param readSeconds таймаут ответа в секундах
     * @return клиент
     */
    @Bean
    public AnalysisClient analysisClient(
            @Value("${gateway.analysis-url}") final String url,
            @Value("${gateway.connect-timeout-seconds}")
            final int connectSeconds,
            @Value("${gateway.read-timeout-seconds}")
            final int readSeconds) {
        return new AnalysisClient(
                restClient(url, connectSeconds, readSeconds));
    }

    private static RestClient restClient(final String url,
                                         final int connectSeconds,
                                         final int readSeconds) {
        final HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(connectSeconds))
                .build();
        final JdkClientHttpRequestFactory factory =
                new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(readSeconds));
        return RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory)
                .build();
    }
}

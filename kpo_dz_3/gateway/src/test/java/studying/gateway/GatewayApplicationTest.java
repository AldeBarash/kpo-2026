package studying.gateway;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

/** Проверка запуска контекста: API Gateway. */
@SpringBootTest
@DisplayName("Приложение: API Gateway")
class GatewayApplicationTest {
    @DisplayName("контекст Spring успешно поднимается")
    @Test
    void contextLoads(@Autowired final ApplicationContext context) {
        assertNotNull(context);
    }
}

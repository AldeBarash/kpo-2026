package studying.gateway.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import studying.gateway.exception.ApplicationErrorCode;
import studying.gateway.exception.ApplicationException;

/** Настоящие клиенты шлюза при адресах, по которым никто не отвечает. */
@SpringBootTest(properties = {
        "gateway.store-url=http://localhost:1",
        "gateway.analysis-url=http://localhost:1"
})
@DisplayName("Клиенты при недоступных сервисах")
class UnavailableServicesTest {
    @DisplayName("Store не отвечает: клиент даёт STORE_UNAVAILABLE")
    @Test
    void storeIsDown(@Autowired final StoreClient client) {
        final UUID id = UUID.randomUUID();

        final ApplicationException ex = assertThrows(
                ApplicationException.class, () -> client.get(id));

        assertEquals(ApplicationErrorCode.STORE_UNAVAILABLE, ex.getCode());
    }

    @DisplayName("Analyze не отвечает: клиент даёт ANALYSIS_UNAVAILABLE")
    @Test
    void analysisIsDown(@Autowired final AnalysisClient client) {
        final UUID id = UUID.randomUUID();

        final ApplicationException ex = assertThrows(
                ApplicationException.class, () -> client.getReport(id));

        assertEquals(ApplicationErrorCode.ANALYSIS_UNAVAILABLE, ex.getCode());
    }
}

package studying.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import studying.payments.entity.Account;
import studying.payments.repository.AccountRepository;

/** Проверка запуска сервиса целиком: H2 вместо PostgreSQL. */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Приложение: Payments Service")
class PaymentsApplicationTest {
    @DisplayName("миграция создаёт таблицу, счёт сохраняется и читается")
    @Test
    void savesAndReadsAccount(
            @Autowired final AccountRepository repository) {
        repository.save(new Account(1L, new BigDecimal("10")));

        final Account found = repository.findById(1L).orElseThrow();

        assertEquals(0, new BigDecimal("10").compareTo(found.getBalance()));
    }
}

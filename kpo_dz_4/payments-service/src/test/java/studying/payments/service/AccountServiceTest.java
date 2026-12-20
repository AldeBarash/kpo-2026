package studying.payments.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import studying.payments.entity.Account;
import studying.payments.exception.ApplicationErrorCode;
import studying.payments.exception.ApplicationException;
import studying.payments.repository.AccountRepository;

/** Тесты {@link AccountService}: репозиторий подменён. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Сервис счетов (AccountService)")
class AccountServiceTest {
    private static final long USER_ID = 1L;

    @Mock
    private AccountRepository repository;

    private AccountService service;

    @BeforeEach
    void setUp() {
        service = new AccountService(repository);
    }

    @DisplayName("создаёт счёт с нулевым балансом")
    @Test
    void createsAccountWithZeroBalance() {
        when(repository.existsById(USER_ID)).thenReturn(false);
        when(repository.save(any(Account.class)))
                .thenAnswer(call -> call.getArgument(0));
        final Account created = service.create(USER_ID);
        assertEquals(USER_ID, created.getUserId().longValue());
        assertEquals(0, BigDecimal.ZERO.compareTo(created.getBalance()));
    }

    @DisplayName("второй счёт у того же пользователя не создаётся")
    @Test
    void rejectsSecondAccount() {
        when(repository.existsById(USER_ID)).thenReturn(true);
        final ApplicationException ex = assertThrows(
                ApplicationException.class, () -> service.create(USER_ID));
        assertEquals(ApplicationErrorCode.ACCOUNT_ALREADY_EXISTS,
                ex.getCode());
        verify(repository, never()).save(any(Account.class));
    }

    @DisplayName("пополняет счёт и возвращает новый баланс")
    @Test
    void depositsMoney() {
        final BigDecimal amount = new BigDecimal("50");
        when(repository.deposit(USER_ID, amount)).thenReturn(1);
        when(repository.findById(USER_ID))
                .thenReturn(Optional.of(new Account(USER_ID, amount)));
        final Account result = service.deposit(USER_ID, amount);
        assertEquals(0, amount.compareTo(result.getBalance()));
    }

    @DisplayName("пополнение несуществующего счёта даёт ACCOUNT_NOT_FOUND")
    @Test
    void depositToMissingAccount() {
        final BigDecimal amount = new BigDecimal("50");
        when(repository.deposit(USER_ID, amount)).thenReturn(0);
        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.deposit(USER_ID, amount));
        assertEquals(ApplicationErrorCode.ACCOUNT_NOT_FOUND, ex.getCode());
    }

    @DisplayName("пополнение отклоняет некорректную сумму")
    @ParameterizedTest
    @ValueSource(strings = {"0", "-5", "1.234"})
    void rejectsInvalidAmount(final String amount) {
        final BigDecimal value = new BigDecimal(amount);
        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.deposit(USER_ID, value));
        assertEquals(ApplicationErrorCode.VALIDATION_ERROR, ex.getCode());
        verifyNoInteractions(repository);
    }

    @DisplayName("пополнение отклоняет пустую сумму")
    @Test
    void rejectsNullAmount() {
        final ApplicationException ex = assertThrows(
                ApplicationException.class,
                () -> service.deposit(USER_ID, null));
        assertEquals(ApplicationErrorCode.VALIDATION_ERROR, ex.getCode());
    }

    @DisplayName("возвращает счёт пользователя")
    @Test
    void returnsAccount() {
        final Account account = new Account(USER_ID, BigDecimal.TEN);
        when(repository.findById(USER_ID)).thenReturn(Optional.of(account));
        assertEquals(account, service.get(USER_ID));
    }

    @DisplayName("счёт не найден: ACCOUNT_NOT_FOUND")
    @Test
    void missingAccount() {
        when(repository.findById(USER_ID)).thenReturn(Optional.empty());
        final ApplicationException ex = assertThrows(
                ApplicationException.class, () -> service.get(USER_ID));
        assertEquals(ApplicationErrorCode.ACCOUNT_NOT_FOUND, ex.getCode());
    }
}

package studying.payments.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import studying.payments.entity.Account;
import studying.payments.exception.ApplicationErrorCode;
import studying.payments.exception.ApplicationException;
import studying.payments.service.AccountService;

/** Тесты HTTP-слоя: сервис подменён, ошибки идут через общий обработчик. */
@ExtendWith(MockitoExtension.class)
@DisplayName("REST API счетов")
class AccountControllerTest {
    private static final String USER = AccountController.USER_HEADER;
    private static final Account ACCOUNT = new Account(1L,
            new BigDecimal("50"));

    @Mock
    private AccountService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new AccountController(service))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @DisplayName("POST /accounts создаёт счёт и возвращает 201")
    @Test
    void createsAccount() throws Exception {
        when(service.create(1L)).thenReturn(ACCOUNT);
        mockMvc.perform(post("/accounts").header(USER, "1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.balance").value(50));
    }

    @DisplayName("повторное создание счёта возвращает 409")
    @Test
    void mapsDuplicateAccount() throws Exception {
        when(service.create(1L)).thenThrow(new ApplicationException(
                ApplicationErrorCode.ACCOUNT_ALREADY_EXISTS, "уже есть"));
        mockMvc.perform(post("/accounts").header(USER, "1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ACCOUNT_ALREADY_EXISTS"));
    }

    @DisplayName("гонка при создании счёта (нарушение ключа) даёт 409")
    @Test
    void mapsConcurrentCreate() throws Exception {
        when(service.create(1L))
                .thenThrow(new DataIntegrityViolationException("duplicate"));
        mockMvc.perform(post("/accounts").header(USER, "1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ACCOUNT_ALREADY_EXISTS"));
    }

    @DisplayName("POST /accounts/deposit пополняет счёт")
    @Test
    void depositsMoney() throws Exception {
        when(service.deposit(1L, new BigDecimal("50"))).thenReturn(ACCOUNT);
        mockMvc.perform(post("/accounts/deposit")
                        .header(USER, "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 50}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(50));
    }

    @DisplayName("пополнение несуществующего счёта возвращает 404")
    @Test
    void mapsMissingAccount() throws Exception {
        when(service.deposit(1L, new BigDecimal("50")))
                .thenThrow(new ApplicationException(
                        ApplicationErrorCode.ACCOUNT_NOT_FOUND, "нет счёта"));
        mockMvc.perform(post("/accounts/deposit")
                        .header(USER, "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 50}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("ACCOUNT_NOT_FOUND"));
    }

    @DisplayName("некорректный JSON в теле возвращает 400")
    @Test
    void rejectsBrokenJson() throws Exception {
        mockMvc.perform(post("/accounts/deposit")
                        .header(USER, "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{amount"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @DisplayName("GET /accounts/balance возвращает баланс")
    @Test
    void returnsBalance() throws Exception {
        when(service.get(1L)).thenReturn(ACCOUNT);
        mockMvc.perform(get("/accounts/balance").header(USER, "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.balance").value(50));
    }

    @DisplayName("без заголовка X-User-Id возвращает 400")
    @Test
    void rejectsMissingHeader() throws Exception {
        mockMvc.perform(get("/accounts/balance"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @DisplayName("нечисловой X-User-Id возвращает 400 VALIDATION_ERROR")
    @Test
    void rejectsNonNumericHeader() throws Exception {
        mockMvc.perform(get("/accounts/balance").header(USER, "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}

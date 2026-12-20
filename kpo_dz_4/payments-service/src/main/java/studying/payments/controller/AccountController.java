package studying.payments.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import studying.payments.dto.AccountResponse;
import studying.payments.dto.DepositRequest;
import studying.payments.service.AccountService;

/** REST API счетов. Пользователь определяется заголовком X-User-Id. */
@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {
    /** Заголовок с идентификатором пользователя. */
    public static final String USER_HEADER = "X-User-Id";

    private final AccountService service;

    /**
     * Создаёт счёт пользователя.
     *
     * @param userId идентификатор пользователя
     * @return созданный счёт
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(
            @RequestHeader(USER_HEADER) final long userId) {
        return AccountResponse.of(service.create(userId));
    }

    /**
     * Пополняет счёт пользователя.
     *
     * @param userId идентификатор пользователя
     * @param request сумма пополнения
     * @return счёт с новым балансом
     */
    @PostMapping("/deposit")
    public AccountResponse deposit(
            @RequestHeader(USER_HEADER) final long userId,
            @RequestBody final DepositRequest request) {
        return AccountResponse.of(service.deposit(userId, request.amount()));
    }

    /**
     * Показывает баланс пользователя.
     *
     * @param userId идентификатор пользователя
     * @return счёт с балансом
     */
    @GetMapping("/balance")
    public AccountResponse balance(
            @RequestHeader(USER_HEADER) final long userId) {
        return AccountResponse.of(service.get(userId));
    }
}
